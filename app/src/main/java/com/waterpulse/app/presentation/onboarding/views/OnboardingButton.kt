package com.waterpulse.app.presentation.onboarding.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.onboarding.util.OnboardingPagerItem

@Composable
internal fun OnboardingButtonsBox(
    currentIndex: Int,
    list: List<OnboardingPagerItem>,
    onNextClicked: ()->Unit,
    onGetPro: () -> Unit, onSkip: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Bottom
    ) {
        if (currentIndex == list.size - 1) {
            OnboardingButton(
                padding = PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp),
                colorId = R.color.ThemeRelatedBG,
                textColorId = R.color.ThemeRelatedContent,
                text = stringResource(R.string.skip),
                onClick = {
                   onSkip()
                }
            )
        }
        OnboardingButton(
            padding = PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 40.dp),
            colorId = R.color.PrimaryColorPrimary,
            textColorId = R.color.white,
            text =
            if (currentIndex == list.size - 1) {
                stringResource(R.string.get_pro)
            } else {
                stringResource(
                    R.string.next
                )
            },
            onClick = {
                if (currentIndex < list.size - 1) {
                    onNextClicked()
                } else {
                    onGetPro()
                }
            }
        )
    }
}

@Composable
internal fun OnboardingButton(
    padding: PaddingValues, colorId: Int, textColorId: Int, text: String, onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(padding)
            .fillMaxWidth()
            .aspectRatio(345f / 50)
            .clip(
                shape = RoundedCornerShape(size = 46.dp)
            )
            .background(
                color = colorResource(colorId),
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(600),
                color = colorResource(textColorId),

                )
        )
    }
}