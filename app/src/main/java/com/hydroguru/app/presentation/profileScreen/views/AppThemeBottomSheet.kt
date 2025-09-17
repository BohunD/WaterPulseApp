package com.hydroguru.app.presentation.profileScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.AppTheme
import com.hydroguru.app.presentation.common.CloseButtonRounded
import com.hydroguru.app.presentation.profileScreen.ProfileButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppThemeBottomSheet(
    onSelect: (AppTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    val bottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden })
    ModalBottomSheet(
        sheetState = bottomSheetState,
        onDismissRequest = { onDismiss() },
        scrimColor = Color.Black.copy(alpha = 0.9f),
        containerColor = colorResource(R.color.MainBG),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(colorResource(R.color.MainBG))
                .padding(start = 16.dp, end = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.profile_app_theme_btn),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
               CloseButtonRounded(paddingValues = PaddingValues()) { onDismiss() }
            }
            Spacer(Modifier.height(32.dp))
            ProfileButton(
                containerColorId = R.color.ThemeRelatedGrayOnWhite,
                textColorId = R.color.ThemeRelatedContent,
                leftIconId = R.drawable.ic_app_theme_light,
                leftIconSize = 24.dp,
                text = stringResource(R.string.profile_theme_option_light),
                showRightIcon = true,
                rightIconTintId = R.color.ThemeRelatedSecondary,
            ) {
                onSelect(AppTheme.LIGHT)
                onDismiss()
            }
            Spacer(modifier = Modifier.height(8.dp))
            ProfileButton(
                containerColorId = R.color.ThemeRelatedGrayOnWhite,
                textColorId = R.color.ThemeRelatedContent,
                leftIconId = R.drawable.ic_app_theme_dark,
                leftIconSize = 24.dp,
                text = stringResource(R.string.profile_theme_option_dark),
                showRightIcon = true,
                rightIconTintId = R.color.ThemeRelatedSecondary,
            ) {
                onSelect(AppTheme.DARK)
                onDismiss()
            }
            Spacer(modifier = Modifier.height(8.dp))

            AppThemeAutoButton(onDismiss, onSelect)
        }
        Spacer(modifier = Modifier.height(49.dp))
    }

}

@Composable
private fun AppThemeAutoButton(
    onDismiss: () -> Unit,
    onSelect: (AppTheme) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
            .clickable {
                onDismiss()
                onSelect(AppTheme.AUTO)
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_app_theme_auto),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = stringResource(R.string.profile_theme_option_auto),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Text(
                text = stringResource(R.string.profile_theme_option_auto_description),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                )
            )
        }
        Spacer(modifier = Modifier.weight(1f))

        Icon(
            painter = painterResource(R.drawable.ic_arrow_next_gray),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = colorResource(R.color.ThemeRelatedSecondary)
        )

    }
}
