package com.waterpulse.app.presentation.profileSettings

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.auth.FacebookAuthHelper
import com.waterpulse.app.auth.GoogleAuthHelper
import com.waterpulse.app.presentation.common.EditMessageDialog
import com.waterpulse.app.presentation.common.LoadingAnimation
import com.waterpulse.app.presentation.profileSettings.viewmodel.ProfileSettingsContract
import com.waterpulse.app.presentation.profileSettings.viewmodel.ProfileSettingsContract.Event
import com.waterpulse.app.presentation.profileSettings.viewmodel.ProfileSettingsViewModel
import com.waterpulse.app.presentation.profileSettings.views.DeleteAccountDialog
import com.waterpulse.app.presentation.profileSettings.views.StartFromBeginningDialog
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use


@Composable
fun ProfileSettingsScreen(
    onBackButton: () -> Unit,
    onLogin: () -> Unit,
) {
    val viewModel: ProfileSettingsViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    effect.collectInLaunchedEffect {
        when (it) {
            is ProfileSettingsContract.Effect.ShowToast -> Toast.makeText(
                context,
                it.message,
                Toast.LENGTH_LONG
            ).show()

            ProfileSettingsContract.Effect.GoToLogin -> {
                onLogin()
            }
        }
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedBG))
            .padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 22.dp.plus(statusBarHeight))
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.MainBG))
                .border(
                    width = 1.5.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable {
                    onBackButton()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_settings),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .padding(1.dp)
                    .size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.profile_settings),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.weight(16f))
        val themeRelatedContentColor = colorResource(R.color.ThemeRelatedContent)
        val themeRelatedMainColor = colorResource(R.color.ThemeRelatedMain)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(themeRelatedMainColor)
                .clickable {
                    event(Event.ChangeUsernameDialogVisibility(true))
                }
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = state.currentName,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = themeRelatedContentColor,
                ),
            )
        }
        Spacer(modifier = Modifier.weight(8f))
        Text(
            text = stringResource(R.string.enter_your_full_name),
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedSecondary),
            )
        )
        Spacer(modifier = Modifier.weight(21f))
        Text(
            text = stringResource(R.string.authorization),
            style = TextStyle(
                fontSize = 20.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.weight(15f))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    colorResource(R.color.ThemeRelatedMain)
                )
        ) {


            AuthorizationConnectionButton(
                iconId = R.drawable.ic_google,
                iconTintId = R.color.RedGoogleBtn,
                text = stringResource(R.string.google),
                isConnected = state.isGoogleConnected
            ) {
                if (state.isGoogleConnected) {
                    event(Event.UnlinkGoogle)
                } else {
                    if (activity != null) {
                        GoogleAuthHelper().signIn(activity) { credential, throwable ->
                            if (credential != null) {
                                event.invoke(
                                    Event.LinkWithCredentials(
                                        credential
                                    )
                                )
                            }
                            throwable?.printStackTrace()
                        }
                    }
                }
            }
            HorizontalDivider(
                color = colorResource(R.color.ThemeRelatedLines), thickness = 1.5.dp,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            )
            AuthorizationConnectionButton(
                iconId = R.drawable.ic_facebook,
                iconTintId = R.color.BlueFacebookBtn,
                text = stringResource(R.string.facebook),
                isConnected = state.isFacebookConnected
            ) {
                if (state.isFacebookConnected) {
                    event(Event.UnlinkFacebook)
                } else {
                    if (activity != null) {
                        FacebookAuthHelper().signIn(activity) { credential, throwable ->
                            if (credential != null) {
                                event.invoke(
                                    Event.LinkWithCredentials(
                                        credential
                                    )
                                )
                            }
                            throwable?.printStackTrace()
                        }
                    }
                }

            }

        }

        Spacer(modifier = Modifier.weight(144f))
        DangerZone(onClearData = {
            event(Event.ChangeClearDataBottomSheetVisibility(true))
        },
            onDeleteAccount = {
                event(Event.ChangeDeleteAccountBottomSheetVisibility(true))
            })
        Spacer(modifier = Modifier.weight(43f))

    }
    if (state.showChangeUsernameDialog) {
        EditMessageDialog(
            header = stringResource(R.string.full_name),
            currentMessage = state.tempName,
            onChangeMessage = { event(Event.SetName(it)) },
            buttonEnabled = state.changeUserNameSaveButtonEnabled,
            onSave = {
                event(Event.SaveName)
                event(Event.ChangeUsernameDialogVisibility(false))
            },
            onDismiss = { event(Event.DismissUsernameDialog) }
        )
    }

    if (state.showClearDataBottomSheet) {
        StartFromBeginningDialog(onDismiss = {
            event(
                Event.ChangeClearDataBottomSheetVisibility(
                    false
                )
            )
        }, onConfirm = { event(Event.ClearData) })
    }

    if (state.showDeleteAccountBottomSheet) {
        DeleteAccountDialog(onDismiss = { event(Event.ChangeDeleteAccountBottomSheetVisibility(false))  },
            onConfirm = { event(Event.DeleteAccount) })

    }
    if(state.isLoading){
        LoadingAnimation()
    }

}

@Composable
private fun AuthorizationConnectionButton(
    iconId: Int,
    iconTintId: Int,
    text: String,
    isConnected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedMain))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconId), contentDescription = null,
            tint = colorResource(iconTintId), modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isConnected) Color.Transparent else colorResource(R.color.ThemeRelatedGrayOnWhite))
                .padding(horizontal = if (isConnected) 0.dp else 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isConnected) {
                Text(
                    text = stringResource(R.string.connected),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.GreenSuccess),
                    )
                )
            } else {

                Text(
                    text = stringResource(R.string.connect),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )

            }
        }
    }
}

@Composable
private fun DangerZone(
    onClearData: () -> Unit,
    onDeleteAccount: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {

        Column(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Transparent)
                .border(
                    color = colorResource(R.color.ThemeRelatedTertiary),
                    width = 1.5.dp,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(start = 12.dp, end = 12.dp, top = 24.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.ThemeRelatedMain)
                    )
                    .clickable { onClearData() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.start_from_beginning),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedContent),
                        )
                    )
                    Text(
                        text = stringResource(R.string.clear_all_records_and_info_about_your_water_intake),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                        )
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_next_gray),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedTertiary),
                    modifier = Modifier
                        .padding(start = 15.dp)
                        .size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.ThemeRelatedMain)
                    )
                    .clickable { onDeleteAccount() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.delete_my_account),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
            }


        }

        Text(
            text = stringResource(R.string.danger_zone),
            modifier = Modifier
                .padding(start = 24.dp)
                .background(colorResource(R.color.ThemeRelatedBG))
                .padding(horizontal = 4.dp),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
    }
}