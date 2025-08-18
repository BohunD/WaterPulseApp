package com.hydroguru.app.presentation.profileScreen.views

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hydroguru.app.R
import com.hydroguru.app.presentation.profileScreen.ProfileButton
import com.hydroguru.app.presentation.profileScreen.viewmodel.ProfileScreenContract

private const val APP_LINK_TEXT = "\uD83D\uDCA7 I’m tracking my water intake with HydroGuru!\n" +
        "Stay hydrated and hit your daily goal easily.\n" +
        "\uD83D\uDCF2 Try it now: https://play.google.com/store/apps/details?id=com.alinqapps.hydroguru"

@Composable
internal fun AppInfoColumn(
    state: ProfileScreenContract.State,
    event: (ProfileScreenContract.Event) -> Unit,
    onAboutApp: ()->Unit
) {
    val context = LocalContext.current
    val appVersion = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }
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
            text = stringResource(R.string.profile_about_app_btn),
            rightText = stringResource(R.string.profile_about_app_btn_version, appVersion?:"1.0.0"),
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
            leftIconId = R.drawable.ic_profile_share,
            leftIconSize = 24.dp,
            text = stringResource(R.string.home_btn_share_with_friend),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {

            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, APP_LINK_TEXT)
                type = "text/plain"
            }
            event(ProfileScreenContract.Event.LogShareAnalytics)
            val shareIntent = Intent.createChooser(sendIntent, context.getString(R.string.home_btn_share_with_friend))
            context.startActivity(shareIntent)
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
            leftIconId = R.drawable.ic_profile_leave_review,
            leftIconSize = 24.dp,
            text = stringResource(R.string.profile_leave_review_btn),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            event(ProfileScreenContract.Event.ChangeRateUsDialogVisibility(true))
        }

    }
}
