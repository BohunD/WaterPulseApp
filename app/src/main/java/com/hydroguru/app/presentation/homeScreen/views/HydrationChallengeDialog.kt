package com.hydroguru.app.presentation.homeScreen.views


import android.view.Gravity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.CloseButtonRounded
import com.hydroguru.app.presentation.login.lightGradientBackground
import com.hydroguru.app.presentation.util.gradientBackground

@Composable
internal fun HydrationChallengeDialog(
    selectedChallengeDuration: Int,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
    onSelectChallenge: (Int) -> Unit,
) {
    LaunchedEffect(Unit) {
        onSelectChallenge(selectedChallengeDuration)
    }

    Dialog(
        onDismissRequest = {
            onDismiss()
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
            val dialogWindowProvider = LocalView.current.parent as DialogWindowProvider
            dialogWindowProvider.window.setGravity(Gravity.BOTTOM)
            (LocalView.current.parent as DialogWindowProvider).window.setDimAmount(0.8f)

            Box(
                modifier = Modifier
                    .padding(bottom = 40.dp)
                    .fillMaxWidth(0.9f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                DialogContent(selectedChallengeDuration, onStart, onDismiss, onSelectChallenge)
            }
        }
    )


}

@Composable
private fun DialogContent(
    selectedChallengeDuration: Int,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
    onSelectChallenge: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 4)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp), verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_challenge_calendar),
                contentDescription = null,
                modifier = Modifier
                    .size(58.dp)
                    .scale(2f),
                tint = Color.Unspecified
            )
            Spacer(Modifier.weight(1f))
            CloseButtonRounded(paddingValues = PaddingValues()) {
                onDismiss()
            }
        }
        Text(
            text = stringResource(R.string.hydration_challenge_title),
            style = TextStyle(
                fontSize = 28.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier
                .padding(start = 24.dp, end = 24.dp)
                .fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        val annotatedText = buildAnnotatedString {
            append(stringResource(R.string.hydration_challenge_body))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.ThemeRelatedContent)
                )
            ) {
                append(stringResource(R.string.hydration_challenge_free_pro_access))
            }

            append(stringResource(R.string.hydration_challenge_as_a_bonus))
        }
        Text(
            text = annotatedText,
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.hydration_challenge_select_challenge),
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedSecondary),
            ),
            modifier = Modifier
                .padding(start = 24.dp)
                .fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .shadow(
                    shape = RoundedCornerShape(16.dp),
                    elevation = 4.dp,
                    spotColor = Color.Gray,
                    ambientColor = Color.Gray
                )
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .border(
                    shape = RoundedCornerShape(16.dp),
                    color = colorResource(R.color.ThemeRelatedLines),
                    width = 1.dp
                )
        ) {
            BonusRow(
                3,
                3,
                stringResource(R.string.hydration_challenge_stay_on_track),
                R.drawable.ic_ellipse_challenge_3_days,
                selectedChallengeDuration == 3
            ) {
                onSelectChallenge(it)
            }
            HorizontalDivider(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines)
            )
            BonusRow(
                7,
                14,
                stringResource(R.string.hydration_challenge_build_a_habit),
                R.drawable.ic_ellipse_challenge_7_days,
                selectedChallengeDuration == 7
            ) {
                onSelectChallenge(it)
            }
            HorizontalDivider(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines)
            )

            BonusRow(
                30,
                90,
                stringResource(R.string.hydration_challenge_transform_your_health),
                R.drawable.ic_ellipse_challenge_30_days,
                selectedChallengeDuration == 30
            ) {
                onSelectChallenge(it)
            }
        }
        Spacer(Modifier.height(8.dp))
        StartButton {
            onStart()
            onDismiss()
        }
        Spacer(modifier = Modifier.height(16.dp))

    }
}

@Composable
private fun StartButton(onStart: () -> Unit) {
    Box {

        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    shape = RoundedCornerShape(60.dp),
                    elevation = 6.dp,
                    spotColor = colorResource(R.color.ChallengeYellowGradientStart),
                    ambientColor = colorResource(R.color.ChallengeYellowGradientStart)
                ),
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    shape = RoundedCornerShape(60.dp),
                    elevation = 8.dp,
                    spotColor = colorResource(R.color.ChallengeYellowGradientStart),
                    ambientColor = colorResource(R.color.ChallengeYellowGradientStart)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .height(58.dp)
                    .padding(start = 8.dp, end = 8.dp, top = 8.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(46.dp))
                    .gradientBackground(
                        colors = listOf(
                            colorResource(R.color.ChallengeYellowGradientStartBorder),
                            colorResource(R.color.ChallengeYellowGradientEnd),
                        ),
                        angle = 271f
                    )
                    .padding(1.dp),
                contentAlignment = Alignment.Center

            ) {


                Box(
                    modifier = Modifier
                        .height(54.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(44.dp))
                        .gradientBackground(
                            colors = listOf(
                                colorResource(R.color.ChallengeYellowGradientStart),
                                colorResource(R.color.ChallengeYellowGradientEnd),
                            ),
                            angle = 272f
                        )
                        .clickable { onStart() },
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = stringResource(R.string.hydration_challenge_start_challenge_btn),
                        style = TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.BlackGradient2),
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BonusRow(
    challengeDays: Int,
    freeProDays: Int,
    text: String,
    iconId: Int,
    isSelected: Boolean,
    onClick: (Int) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                onClick(challengeDays)
            }, verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(0.8f)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconId),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                val annotatedText = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(900),
                            color = colorResource(R.color.ThemeRelatedContent)
                        )
                    ) {
                        append(stringResource(R.string.hydration_challenge_days, challengeDays))
                    }

                    append(" - $text")
                }
                Text(
                    text = annotatedText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.hydration_challenge_reward_days_free_pro, freeProDays),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.PrimaryColorPrimary),
                    ),


                    )

            }
        }
        Box(
            modifier = Modifier.weight(0.1f)
        ) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .then(
                        if (isSelected)
                            Modifier
                        else Modifier.border(
                            shape = RoundedCornerShape(4.dp),
                            color = colorResource(R.color.ThemeRelatedLines),
                            width = 1.dp
                        )
                    )
                    .align(Alignment.CenterEnd)
                    .background(colorResource(if (isSelected) R.color.PrimaryColorPrimary else R.color.ThemeRelatedMain)),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tick),
                        modifier = Modifier.size(16.dp),
                        tint = colorResource(R.color.white),
                        contentDescription = null
                    )
                }
            }
        }

    }
}

@Preview
@Composable
fun previewDialog() {
    HydrationChallengeDialog(3, {}, {}) { }
}