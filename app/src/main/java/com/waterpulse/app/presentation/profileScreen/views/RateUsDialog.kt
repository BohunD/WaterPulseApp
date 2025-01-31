package com.waterpulse.app.presentation.profileScreen.views

import android.view.Gravity
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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

@Composable
internal fun RateUsDialog(
    selectedRate: Int,
    onSelectRating: (Int) -> Unit,
    onRate: () -> Unit,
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
                    .fillMaxWidth(0.9f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                DialogContent(selectedRate, onSelectRating, onRate, onDismiss)
            }
        }
    )


}

@Composable
private fun DialogContent(
    selectedRate: Int,
    onSelectRating: (Int) -> Unit,
    onRate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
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
                painter = painterResource(R.drawable.ic_star_rounded), contentDescription = null,
                modifier = Modifier.size(58.dp), tint = Color.Unspecified
            )
            Spacer(Modifier.weight(1f))
            CloseButtonRounded(paddingValues = PaddingValues()) {
                onDismiss()
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = stringResource(R.string.it_is_extremely_important_for_us_to_know_your_opinion),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.we_are_working_to_make_waterpulse_better_please_share_your_impressions_of_using_the_application),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        val interactionSource = remember { MutableInteractionSource() }
        Spacer(modifier = Modifier.height(32.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 1..selectedRate) {
                Icon(
                    painter = painterResource(R.drawable.ic_start_active),
                    tint = Color.Unspecified,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                        .clickable(
                            interactionSource,
                            indication = null
                        ) {
                            onSelectRating(i)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                )
            }
            for (i in selectedRate + 1..5) {
                Icon(
                    painter = painterResource(R.drawable.ic_star_inactive),
                    tint = colorResource(R.color.ThemeRelatedGrayOnWhite),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                        .clickable(
                            interactionSource,
                            indication = null
                        ) {
                            onSelectRating(i)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        RoundedButton(
            text = stringResource(R.string.rate_us),
            containerColorId = R.color.PrimaryColorPrimary,
            textColorId = R.color.white,
            paddingValues = PaddingValues(),
            textStyle = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.white)
            )
        ) {
            onRate()
            onDismiss()
        }
        Spacer(modifier = Modifier.height(16.dp))

    }
}
