package com.hydroguru.app.presentation.dataprivacy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.dataprivacy.viewmodel.DataPrivacyContract
import com.hydroguru.app.presentation.dataprivacy.viewmodel.DataPrivacyViewModel
import com.hydroguru.app.ui.mvi.use

@Composable
fun DataPrivacyScreen(onBackPressed: () -> Unit) {
    val viewModel: DataPrivacyViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(colorResource(R.color.ThemeRelatedBG))
                .padding(horizontal = 16.dp),
    ) {
        ButtonBack { onBackPressed() }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.data_and_privacy_title),
            style =
                TextStyle(
                    fontSize = 40.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
        )

        Spacer(Modifier.height(21.dp))

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .shadow(shape = RoundedCornerShape(16.dp), spotColor = Color.Gray, ambientColor = Color.Gray, elevation = 10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.ThemeRelatedMain),
                    )
                    .padding(21.dp),
        ) {
            OptionContent(
                headerText = stringResource(R.string.data_and_privacy_enable_firebase_analytics_title),
                bodyText =
                    stringResource(R.string.data_and_privacy_enable_firebase_analytics_description),
                isChecked = state.firebaseAnalyticsAllowed,
                onCheck = {event(DataPrivacyContract.Event.AllowFirebaseAnalytics)},
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .shadow(shape = RoundedCornerShape(16.dp), spotColor = Color.Gray, ambientColor = Color.Gray, elevation = 10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.ThemeRelatedMain),
                    )
                    .padding(21.dp),
        ) {
            OptionContent(
                headerText = stringResource(R.string.data_and_privacy_allow_analytics_storage_title),
                bodyText = stringResource(R.string.data_and_privacy_allow_analytics_storage_description),
                isChecked = state.analyticsStorageAllowed,
                onCheck = {event(DataPrivacyContract.Event.AllowAnalyticsStorage)},
            )

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines),
            )

            Spacer(Modifier.height(12.dp))

            OptionContent(
                headerText = stringResource(R.string.data_and_privacy_allow_ad_storage_title),
                bodyText = stringResource(R.string.data_and_privacy_allow_ad_storage_description),
                isChecked = state.adStorageAllowed,
                onCheck = {event(DataPrivacyContract.Event.AllowAdStorage)},
            )

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines),
            )

            Spacer(Modifier.height(12.dp))

            OptionContent(
                headerText = stringResource(R.string.data_and_privacy_allow_ad_user_data_title),
                bodyText = stringResource(R.string.data_and_privacy_allow_ad_user_data_description),
                isChecked = state.adUserDataAllowed,
                onCheck = {event(DataPrivacyContract.Event.AllowAdUserData)},
            )

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines),
            )

            Spacer(Modifier.height(12.dp))

            OptionContent(
                headerText = stringResource(R.string.data_and_privacy_allow_ad_personalization_title),
                bodyText = stringResource(R.string.data_and_privacy_allow_ad_personalization_description),
                isChecked = state.adPersonalizationAllowed,
                onCheck = {event(DataPrivacyContract.Event.AllowAdPersonalization)},
            )
        }
        Spacer(Modifier
            .navigationBarsPadding()
            .height(36.dp))
    }
}

@Composable
private fun OptionContent(
    headerText: String,
    bodyText: String,
    isChecked: Boolean,
    onCheck: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = headerText,
                style =
                    TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
            )

            Spacer(modifier = Modifier.weight(1f))

            CustomSwitchButton(
                modifier =
                    Modifier
                        .width(57.dp)
                        .height(28.dp),
                isChecked = isChecked,
                onCheckedChange = onCheck,
                onText = "",
                offText = "",
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = bodyText,
            modifier = Modifier.fillMaxWidth(),
            style =
                TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                ),
        )
    }
}
