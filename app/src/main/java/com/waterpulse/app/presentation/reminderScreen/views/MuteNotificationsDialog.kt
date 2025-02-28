package com.waterpulse.app.presentation.reminderScreen.views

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.CloseButtonRounded
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.login.lightGradientBackground
import com.waterpulse.app.presentation.util.rememberHapticFeedbackHelper


@Composable
internal fun MuteNotificationsDialog(
    onNotify: () -> Unit,
    onMuteForHour: () -> Unit,
    onMuteFor8Hours: () -> Unit,
    onMuteFor3Days: () -> Unit,
    onMuteForever: () -> Unit,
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


            DialogContent(
                onNotify,
                onMuteForHour,
                onMuteFor8Hours,
                onMuteFor3Days,
                onMuteForever,
                onDismiss
            )

        }
    )


}

@Composable
private fun DialogContent(
    onNotify: () -> Unit,
    onMuteForHour: () -> Unit,
    onMuteFor8Hours: () -> Unit,
    onMuteFor3Days: () -> Unit,
    onMuteForever: () -> Unit,
    onDismiss: () -> Unit,
) {
    val hapticHelper = rememberHapticFeedbackHelper()
    Column(
        modifier = Modifier
            .padding(bottom = 40.dp)
            .fillMaxWidth(0.9f)
            .clip(RoundedCornerShape(24.dp))
            .background(color = colorResource(R.color.ThemeRelatedMain))
            .border(
                color = colorResource(R.color.PrimaryColorPrimaryBG), width = 3.dp,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, start = 8.dp, end = 8.dp), verticalAlignment = Alignment.Top
        ) {
            Text(
                text = stringResource(R.string.mute_notifications),
                style = TextStyle(
                    fontSize = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.weight(1f))
            CloseButtonRounded(paddingValues = PaddingValues()) {
                onDismiss()
            }
        }
        Spacer(modifier = Modifier.height(21.dp))
        MuteButton(
            text = stringResource(R.string.notify_me),
            textColorId = R.color.PrimaryColorPrimary,
            backgroundColorId = R.color.PrimaryColorPrimaryBG
        ) {
            onNotify()
            onDismiss()
        }


    Spacer(modifier = Modifier.height(21.dp))
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = colorResource(R.color.ThemeRelatedLines)
    )
    Spacer(modifier = Modifier.height(21.dp))
    MuteButton(
        text = stringResource(R.string.for_hour),
        textColorId = R.color.ThemeRelatedContent,
        backgroundColorId = R.color.ThemeRelatedGrayOnWhite
    ) {
        onMuteForHour()
        onDismiss()
    }
    Spacer(modifier = Modifier.height(8.dp))
    MuteButton(
        text = stringResource(R.string.for_8_hours),
        textColorId = R.color.ThemeRelatedContent,
        backgroundColorId = R.color.ThemeRelatedGrayOnWhite
    ) {
        onMuteFor8Hours()
        onDismiss()
    }
    Spacer(modifier = Modifier.height(8.dp))
    MuteButton(
        text = stringResource(R.string.for_3_days),
        textColorId = R.color.ThemeRelatedContent,
        backgroundColorId = R.color.ThemeRelatedGrayOnWhite
    ) {
        onMuteFor3Days()
        onDismiss()
    }
    Spacer(modifier = Modifier.height(21.dp))
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = colorResource(R.color.ThemeRelatedLines)
    )
    Spacer(modifier = Modifier.height(21.dp))
    MuteButton(
        text = stringResource(R.string.mute_forever),
        bodyText = stringResource(R.string.you_can_miss_important_messages),
        textColorId = R.color.SuccessFail100,
        backgroundColorId = R.color.SuccessFail20
    ) {
        onMuteForever()
    }
    Spacer(modifier = Modifier.height(24.dp))
}
}

@Composable
fun MuteButton(
    text: String,
    bodyText: String = "",
    textColorId: Int,
    backgroundColorId: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(backgroundColorId))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_notifications_off),
            contentDescription = null,
            tint = if (textColorId == R.color.ThemeRelatedContent) Color.Unspecified else colorResource(
                textColorId
            ),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(textColorId),
                ),
            )
            if (bodyText.isNotEmpty()) {
                Text(
                    text = bodyText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(textColorId),
                    )
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            painter = painterResource(R.drawable.ic_arrow_next_gray),
            contentDescription = null,
            tint = if (textColorId == R.color.SuccessFail100) colorResource(R.color.SuccessFail100) else colorResource(R.color.ThemeRelatedSecondary),
            modifier = Modifier.size(24.dp)
        )

    }
}