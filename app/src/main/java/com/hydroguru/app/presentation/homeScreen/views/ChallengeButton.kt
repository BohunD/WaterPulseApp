package com.hydroguru.app.presentation.homeScreen.views

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.hydroguru.app.presentation.util.gradientBackground
import kotlinx.coroutines.delay

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ChallengeButton(
    challengeIsActive: Boolean,
    challengeDuration: Int,
    challengeTarget: Int,
    showAnimation: Boolean = true,
    onClick: () -> Unit,
) {
    var showIcon by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (showAnimation) {
            while (true) {
                delay(3000)
                showIcon = !showIcon
            }
        }
    }
    Box(
        modifier =
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    color = Color.Transparent
                )
                .border(width = 2.dp, color = Color.White.copy(alpha = 0.5f), shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .gradientBackground(
                        colors =
                            listOf(
                                Color.White,
                                Color.White,
                                Color(0xFFBCE4ED),
                            ),
                        angle = 315f,
                    )
                    .clickable {
                        onClick()
                    },
            contentAlignment = Alignment.Center,
        ) {
            if (!challengeIsActive) {
                Icon(
                    painter = painterResource(R.drawable.ic_star_challenge_btn),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .fillMaxSize()
                            .scale(1.5f),
                    tint = Color.Unspecified,
                )
            } else {
                AnimatedContent(
                    modifier = Modifier.size(40.dp),
                    targetState = showIcon,
                    transitionSpec = {
                        (
                                slideInVertically(
                                    animationSpec = tween(700),
                                    initialOffsetY = { fullHeight: Int -> fullHeight },
                                ) + fadeIn() with slideOutVertically(
                                    animationSpec = tween(700),
                                    targetOffsetY = { fullHeight: Int -> -fullHeight },
                                ) + fadeOut()
                                ).using(
                                SizeTransform(clip = true),
                            )
                    },
                ) { isIconVisible ->

                    if (isIconVisible) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star_challenge_btn),
                            contentDescription = null,
                            modifier =
                                Modifier
                                    .align(Alignment.Center)
                                    .size(20.5.dp)
                                    .scale(1.5f),
                            tint = Color.Unspecified,
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$challengeDuration/$challengeTarget",
                                modifier = Modifier.align(Alignment.Center),
                                style =
                                    TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(700),
                                        color = Color(0xFFFFA600),
                                        textAlign = TextAlign.Center,
                                    ),
                            )
                        }
                        }
                }
            }
        }

        if(challengeDuration.toFloat() != 0f && challengeTarget.toFloat() !=0f) {
            CircularProgressIndicator(
                progress = {
                    challengeDuration.toFloat() / challengeTarget.toFloat()
                },
                trackColor = Color.Transparent,
                color = colorResource(R.color.white),
                strokeWidth = 2.dp,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                modifier =
                    Modifier
                        .fillMaxSize(),
            )
        }
    }
}