package com.waterpulse.app.presentation.profileScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.profileScreen.ProfileButton
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenContract

@Composable
internal fun AppInfoColumn(
    state: ProfileScreenContract.State,
    event: (ProfileScreenContract.Event) -> Unit,
    onAboutApp: ()->Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedMain)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_about_app,
            leftIconSize = 24.dp,
            text = stringResource(R.string.about_app),
            rightText = stringResource(R.string.ver, state.currentAppVersion),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            onAboutApp()
        }
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.5.dp
        )

        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_rate_us,
            leftIconSize = 24.dp,
            text = stringResource(R.string.rate_us),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            event(ProfileScreenContract.Event.ChangeRateUsDialogVisibility(true))
        }
        /*HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.5.dp
        )*/

        /*ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_support_us,
            leftIconSize = 24.dp,
            text = stringResource(R.string.support_us),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) { }*/
    }
}
