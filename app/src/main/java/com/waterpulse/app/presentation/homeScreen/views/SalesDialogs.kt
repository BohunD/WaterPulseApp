package com.waterpulse.app.presentation.homeScreen.views

import android.view.Gravity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.CloseButtonRounded
import com.waterpulse.app.presentation.common.RoundedButtonCenterContent
import com.waterpulse.app.presentation.login.lightGradientBackground
import com.waterpulse.app.presentation.util.gradientBackground
import kotlin.random.Random

private const val IMAGE_HEIGHT_DEFAULT = -1

@Composable
fun ShowRandomProDialog(
    randomizeButtonText: Boolean = false,
    onDismiss: () -> Unit,
    onGetPro: () -> Unit
) {
    val dialogIndex by remember { mutableStateOf(Random.nextInt(3)) }
    val buttonText by remember {
        mutableStateOf(
            if (randomizeButtonText) {
                listOf("Get Pro", "Start 3 days free trial").random()
            } else {
                "Get Pro"
            }
        )
    }

    when (dialogIndex) {
        0 -> SaveTimeWithProDialog(buttonText, onDismiss, onGetPro)
        1 -> EnjoyAdFreeExperienceDialog(buttonText, onDismiss, onGetPro)
        2 -> PersonalizeNotificationsDialog(buttonText, onDismiss, onGetPro)
    }
}


@Composable
fun SaveTimeWithProDialog(buttonText: String, onDismiss: () -> Unit, onGetPro: () -> Unit) {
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
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                SaveTimeWithProDialogContent(
                    buttonText, onGetPro, onDismiss
                )
            }
        }
    )

}
@Composable
private fun SaveTimeWithProDialogContent(
    buttonText: String,
    onSeeSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    var imageHeight by remember { mutableStateOf(IMAGE_HEIGHT_DEFAULT.dp) }
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 4)
            .fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Image(
            painter = painterResource(R.drawable.save_time_with_pro),
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    imageHeight = with(density) { coordinates.size.height.toDp() }
                },
            contentDescription = null,
            contentScale = ContentScale.FillWidth
        )

        CloseButtonRounded(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp, top = 13.dp),
            paddingValues = PaddingValues()
        ) {
            onDismiss()
        }

        if(imageHeight!=IMAGE_HEIGHT_DEFAULT.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = imageHeight - 100.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.save_time_with_pro),
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(900),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.add_water_directly_from_notifications_without_opening_the_app_saving_you_15_30_seconds_with_every_entry),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(modifier = Modifier.height(52.dp))
                RoundedButtonCenterContent(
                    modifier = Modifier
                        .clip(RoundedCornerShape(46.dp))
                        .gradientBackground(
                            colors = listOf(
                                colorResource(R.color.YellowGradientStart),
                                colorResource(R.color.YellowGradientEnd),
                            ),
                            angle = 0f
                        )
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    text = buttonText,
                    textColorId = R.color.BlackGradient2,
                    paddingValues = PaddingValues(),
                    iconId = R.drawable.ic_crown,
                    iconHeight = 24.dp,
                    iconWidth = 24.dp,
                ) {
                    onSeeSuccess()
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}


@Composable
fun EnjoyAdFreeExperienceDialog(buttonText: String, onDismiss: () -> Unit, onGetPro: () -> Unit) {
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
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                EnjoyAdFreeExperienceDialogContent(
                    buttonText, onGetPro, onDismiss
                )
            }
        }
    )

}
@Composable
private fun EnjoyAdFreeExperienceDialogContent(
    buttonText: String,
    onSeeSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    var imageHeight by remember { mutableStateOf(IMAGE_HEIGHT_DEFAULT.dp) }
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 4)
            .fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Image(
            painter = painterResource(R.drawable.enjoy_ad_free),
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    imageHeight = with(density) { coordinates.size.height.toDp() }
                },
            contentDescription = null,
            contentScale = ContentScale.FillWidth
        )

        CloseButtonRounded(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp, top = 13.dp),
            paddingValues = PaddingValues()
        ) {
            onDismiss()
        }
        if(imageHeight!=IMAGE_HEIGHT_DEFAULT.dp) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = imageHeight - 100.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.enjoy_an_ad_free_experience),
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(900),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.tired_of_ads_upgrade_to_pro_and_remove_all_ads_for_a_seamless_and_uninterrupted_experience),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(modifier = Modifier.height(52.dp))
                RoundedButtonCenterContent(
                    modifier = Modifier
                        .clip(RoundedCornerShape(46.dp))
                        .gradientBackground(
                            colors = listOf(
                                colorResource(R.color.YellowGradientStart),
                                colorResource(R.color.YellowGradientEnd),
                            ),
                            angle = 0f
                        )
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    text = buttonText,
                    textColorId = R.color.BlackGradient2,
                    paddingValues = PaddingValues(),
                    iconId = R.drawable.ic_crown,
                    iconHeight = 24.dp,
                    iconWidth = 24.dp,
                ) {
                    onSeeSuccess()
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}



@Composable
fun PersonalizeNotificationsDialog(buttonText: String, onDismiss: () -> Unit, onGetPro: () -> Unit) {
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
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                PersonalizeNotificationsDialogContent(
                    buttonText, onGetPro, onDismiss
                )
            }
        }
    )

}


@Composable
private fun PersonalizeNotificationsDialogContent(
    buttonText: String,
    onSeeSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    var imageHeight by remember { mutableStateOf(IMAGE_HEIGHT_DEFAULT.dp) }
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 4)
            .fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Image(
            painter = painterResource(R.drawable.personalize_your_notifications),
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    imageHeight = with(density) { coordinates.size.height.toDp() }
                },
            contentDescription = null,
            contentScale = ContentScale.FillWidth
        )

        CloseButtonRounded(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp, top = 13.dp),
            paddingValues = PaddingValues()
        ) {
            onDismiss()
        }
        if(imageHeight!= (IMAGE_HEIGHT_DEFAULT).dp) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = imageHeight - 100.dp)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    text = stringResource(R.string.personalize_your_notifications),
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(900),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp).fillMaxWidth(),
                    text = stringResource(R.string.upgrade_to_pro_and_unlock_the_ability_to_set_custom_messages_and_choose_sounds_that_suit_your_vibe),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(modifier = Modifier.height(18.dp))
                RoundedButtonCenterContent(
                    modifier = Modifier
                        .clip(RoundedCornerShape(46.dp))
                        .gradientBackground(
                            colors = listOf(
                                colorResource(R.color.YellowGradientStart),
                                colorResource(R.color.YellowGradientEnd),
                            ),
                            angle = 0f
                        )
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    text = buttonText,
                    textColorId = R.color.BlackGradient2,
                    paddingValues = PaddingValues(),
                    iconId = R.drawable.ic_crown,
                    iconHeight = 24.dp,
                    iconWidth = 24.dp,
                ) {
                    onSeeSuccess()
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    text = buildAnnotatedString {
                        append("Enjoy all premium features for 3 days at no cost.\nAfterward, continue for just ")
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.black)
                            )
                        ) {
                            append("$1.99/month")
                        }
                        append(". Cancel anytime.")
                    },
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.raleway)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.height(17.dp))
            }
        }
    }
}

