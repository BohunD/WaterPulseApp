@file:Suppress("UNREACHABLE_CODE")

package com.waterpulse.app.presentation.homeScreen.views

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import coil3.compose.AsyncImage
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.common.CloseButtonRounded
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.common.RoundedButtonCenterContent
import com.waterpulse.app.presentation.login.lightGradientBackground
import kotlinx.coroutines.delay


@Composable
internal fun UnlockTipDialog(
    currentTip: TipInfo,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit,
) {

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
                    .fillMaxWidth(0.95f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                DialogContent(currentTip, onWatchAd, onDismiss)
            }
        }
    )


}

@Composable
private fun DialogContent(
    currentTip: TipInfo,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit,
) {
    val timeLeftState = remember { mutableStateOf(getUnlockTimeLeft(currentTip.unlockDateTime)) }

    LaunchedEffect(currentTip.unlockDateTime) {
        while (true) {
            getUnlockTimeLeft(currentTip.unlockDateTime).also { timeLeftState.value = it }
            delay(1000L)
        }
    }
    Column(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 6)
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp), verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_info_rounded_blue),
                contentDescription = null,
                modifier = Modifier.size(58.dp),
                tint = Color.Unspecified
            )
            Spacer(Modifier.weight(1f))
            CloseButtonRounded(paddingValues = PaddingValues()) {
                onDismiss()
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.daily_tips),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.this_tip_will_be_available_tomorrow_please_check_back_later_to_access_it),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    shape = RoundedCornerShape(16.dp)
                )
                .background(Color.Transparent)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(2.2f)) {
                    Text(
                        text = "Tip",
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Text(
                        text = currentTip.title,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedContent),
                        )
                    )
                }
                Spacer(
                    Modifier
                        .weight(0.1f)
                        .defaultMinSize(minWidth = 30.dp))
                Box(
                    Modifier.weight(0.4f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    AsyncImage(
                        model = currentTip.mainImage,
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentDescription = null,
                        contentScale = ContentScale.FillHeight
                    )
                }
            }
            HorizontalDivider(
                color = colorResource(R.color.ThemeRelatedLines), thickness = 1.dp,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Unlock In:",
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Text(
                        text = timeLeftState.value,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedContent),
                        )
                    )
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    painter = painterResource(R.drawable.ic_timer),
                    contentDescription = null,
                    tint = colorResource(R.color.PrimaryColorPrimary),
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.if_you_don_t_want_to_wait_you_can_unlock_it_right_now),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(Modifier.height(24.dp))
        RoundedButtonCenterContent(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(46.dp))
                .background(
                    colorResource(R.color.PrimaryColorPrimary)
                ),
            text = stringResource(R.string.watch_ad_to_unlock_now),
            textColorId = R.color.white,
            paddingValues = PaddingValues(),
            iconId = R.drawable.ic_play,
            iconHeight = 24.dp,
            iconWidth = 24.dp,
        ) {
            onWatchAd()
            onDismiss()
        }
        Spacer(Modifier.height(40.dp))

    }
}
