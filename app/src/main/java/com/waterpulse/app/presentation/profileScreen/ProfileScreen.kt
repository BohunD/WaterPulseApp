package com.waterpulse.app.presentation.profileScreen

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.View
import android.view.ViewGroup.OnHierarchyChangeListener
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.nativead.AdChoicesView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.waterpulse.app.R
import com.waterpulse.app.auth.FacebookAuthHelper
import com.waterpulse.app.auth.GoogleAuthHelper
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.presentation.aboutApp.OpenEmailSender
import com.waterpulse.app.presentation.common.LoadingAnimation
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenContract
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenViewModel
import com.waterpulse.app.presentation.profileScreen.views.AppInfoColumn
import com.waterpulse.app.presentation.profileScreen.views.AppSettingsColumn
import com.waterpulse.app.presentation.profileScreen.views.LoginBottomSheet
import com.waterpulse.app.presentation.profileScreen.views.LogoutDialog
import com.waterpulse.app.presentation.profileScreen.views.RateUsDialog
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use

@Composable
fun ProfileScreen(
    mainViewModel: MainActivityViewModel,
    onSetupDailyGoal: () -> Unit,
    onProfileSettingsScreen: () -> Unit,
    onLogout: () -> Unit,
    onRegistration: () -> Unit,
    onGetPro: () -> Unit,
    onAboutApp: () -> Unit,
) {
    val viewModel: ProfileScreenViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    LaunchedEffect(Unit) {
        event(ProfileScreenContract.Event.GetInfoFromDb)
    }
    val context = LocalContext.current
    val nativeAd by mainViewModel.nativeAd.collectAsState()


    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                event(ProfileScreenContract.Event.SetEmailSenderVisibility(false))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val activity = context as? ComponentActivity
    effect.collectInLaunchedEffect {
        when (it) {
            ProfileScreenContract.Effect.GoToLogin -> {
                event(ProfileScreenContract.Event.ChangeLogoutDialogVisibility(false))
            }

            is ProfileScreenContract.Effect.ShowToast -> {
                Toast.makeText(
                    context,
                    it.message,
                    Toast.LENGTH_LONG
                ).show()
            }

            ProfileScreenContract.Effect.GoToRegistration -> {
                onRegistration()
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedBG))
    ) {
        if (state.loggedIn == true && state.user != null) {
            AuthorizedUserHeader(
                state.user.username,
                state.user.email,
                state.user.subscriptionType == SubscriptionType.PAID
            ) { onProfileSettingsScreen() }
            Spacer(modifier = Modifier.size(16.dp))

        } else {
            GuestHeader {
                event(ProfileScreenContract.Event.ChangeLoginDialogVisibility(true))
            }
        }
        if(state.loggedIn == false) {
            Spacer(modifier = Modifier.size(16.dp))
        }
        if (state.user?.subscriptionType != SubscriptionType.PAID) {
            GetProButton {
                onGetPro()
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        AppSettingsColumn(state, event) { onSetupDailyGoal() }
        Spacer(modifier = Modifier.height(10.dp))
        AppInfoColumn(state, event, onAboutApp)
        Spacer(modifier = Modifier.height(10.dp))
        if (state.loggedIn == true) {
            ProfileButton(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorResource(R.color.ThemeRelatedMain)),
                containerColorId = R.color.Transparent,
                textColorId = R.color.ThemeRelatedContent,
                leftIconId = R.drawable.ic_profile_logout,
                leftIconSize = 24.dp,
                text = stringResource(R.string.log_out),
                rightIconTintId = R.color.ThemeRelatedTertiary,
                showRightIcon = false
            ) {
                event(ProfileScreenContract.Event.ChangeLogoutDialogVisibility(true))
            }
        }
        val inflater = android.view.LayoutInflater.from(context)
       // val adView = inflater.inflate(R.layout.native_ad_layout, null) as NativeAdView
        //Spacer(modifier = Modifier.height(16.dp))
        /*Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            nativeAd?.let { ad ->
                NativeAdView(adView, ad)
            }
        }*/
        val bottomBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetBottom.toDp()
        }
        Spacer(Modifier.height(bottomBarHeight+100.dp))

    }

    if (state.showLogoutDialog) {
        LogoutDialog(
            onDismiss = { event(ProfileScreenContract.Event.ChangeLogoutDialogVisibility(false)) },
            onLogout = {
                onLogout()
                event(ProfileScreenContract.Event.ClearLocalData)
            }
        )
    }

    if (state.showRateUsDialog) {
        RateUsDialog(
            selectedRate = state.selectedRating,
            onSelectRating = { event(ProfileScreenContract.Event.SelectRating(it)) },
            onRate = {
                event(ProfileScreenContract.Event.ChangeRateUsDialogVisibility(false))
                if(state.selectedRating<=3){
                    event(ProfileScreenContract.Event.SetEmailSenderVisibility(true))
                }else {
                    val playStoreUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl))
                    context.startActivity(intent)
                }
            }
            ) {
            event(ProfileScreenContract.Event.ChangeRateUsDialogVisibility(false))
        }
    }
    if (state.showEmailSender) {
        OpenEmailSender(ctx = context)
    }

    if (state.showLoginDialog) {
        LoginBottomSheet(
            onDismiss = { event(ProfileScreenContract.Event.ChangeLoginDialogVisibility(false)) },
            onContinueWithGoogle = {
                if (activity != null) {
                    GoogleAuthHelper().signIn(activity) { credential, throwable ->
                        if (credential != null) {
                            event.invoke(ProfileScreenContract.Event.SignIn(credential))
                        }
                        throwable?.printStackTrace()
                    }
                }
            },
            onContinueWithFacebook = {
                if (activity != null) {
                    FacebookAuthHelper().signIn(activity) { credential, throwable ->
                        Log.w("TAG", "FacebookSignInButton: ")
                        if (credential != null) {
                            event.invoke(ProfileScreenContract.Event.SignIn(credential))
                        }
                        throwable?.printStackTrace()
                    }
                }
            }
        )
    }
    if(state.isLoading){
        LoadingAnimation()
    }

}


@Composable
private fun BoxScope.NativeAdView(
    adView: NativeAdView,
    ad: NativeAd,
) {
    AndroidView(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        factory = { context ->
            adView.headlineView = adView.findViewById(R.id.ad_headline)
            (adView.headlineView as TextView).text = ad.headline

            adView.mediaView = adView.findViewById(R.id.ad_media)
            adView.mediaView?.setOnHierarchyChangeListener(object : OnHierarchyChangeListener {
                override fun onChildViewAdded(parent: View, child: View) {
                    if (child is ImageView) {
                        child.adjustViewBounds = true
                    }
                }

                override fun onChildViewRemoved(parent: View, child: View) {}
            })
            adView.mediaView?.setMediaContent(ad.mediaContent)

            adView.iconView = adView.findViewById(R.id.ad_icon)
            ad.icon?.let { icon ->
                (adView.iconView as ImageView).setImageDrawable(icon.drawable)
                adView.iconView?.visibility = View.VISIBLE
            } ?: run {
                adView.iconView?.visibility = View.GONE
            }

            adView.bodyView = adView.findViewById(R.id.ad_body)
            ad.body?.let {
                (adView.bodyView as TextView).text = it
                adView.bodyView?.visibility = View.VISIBLE
            } ?: run {
                adView.bodyView?.visibility = View.GONE
            }


            adView.findViewById<RatingBar>(R.id.ad_stars)?.let { ratingBar ->
                if (ad.starRating != null) {
                    ratingBar.rating = ad.starRating!!.toFloat()
                    ratingBar.visibility = View.VISIBLE
                } else {
                    ratingBar.visibility = View.GONE
                }
            }

            adView.callToActionView = adView.findViewById(R.id.btn_install)
            adView.callToActionView?.let { button ->
                (button as TextView).text = ad.callToAction
                button.visibility = View.VISIBLE
            }

            val adChoicesView = AdChoicesView(context)
            adView.setAdChoicesView(adChoicesView)

            adView.setNativeAd(ad)
            adView
        },
    )
}

@Composable
private fun GetProButton(onClick: () -> Unit) {
    ProfileButton(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.BlackGradient1),
                    colorResource(R.color.BlackGradient2),
                ),
                angle = 0f
            ),
        containerColorId = R.color.Transparent,
        textColorId = R.color.white,
        leftIconId = R.drawable.ic_crown_in_frame,
        leftIconSize = 36.dp,
        text = stringResource(R.string.get_pro),
        rightIconTintId = R.color.NeurtalsAlphaL30,
        showRightIcon = true
    ) { onClick() }
}


@Composable
fun GuestHeader(onLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.GradientFullBlue1),
                    colorResource(R.color.GradientFullBlue2)
                ), angle = 270f
            )
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo), contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .padding(top = 46.dp)
                .height(69.dp)
                .width(58.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.login_to_your_account),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.white),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.this_will_allow_you_to_store_and_not_lose_secure_all_your_statistics_and_data),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.white),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        RoundedButton(
            text = stringResource(R.string.login),
            textColorId = R.color.white, containerColorId = R.color.dark,
            paddingValues = PaddingValues()
        ) {
            onLogin()
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun AuthorizedUserHeader(username: String, email: String, isPro: Boolean, onSettings: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.GradientFullBlue1),
                    colorResource(R.color.GradientFullBlue2)
                ), angle = 270f
            )

    ) {
        Text(
            text = stringResource(R.string.my_profile),
            modifier = Modifier.padding(start = 16.dp, top = 70.dp),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.white),
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = if (isPro) 10.dp else 18.dp,
                    start = if (isPro) 10.dp else 16.dp,
                    end = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Icon(
                    painter = painterResource(R.drawable.ic_user_avatar),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            top = if (isPro) 16.dp else 0.dp,
                            start = if (isPro) 6.dp else 0.dp
                        )
                        .size(48.dp)
                )
                /*if (isPro) {
                    Icon(
                        painter = painterResource(R.drawable.ic_crown_inclined),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(24.dp),
                        tint = Color.Unspecified
                    )
                }*/ //TODO TEST VERSION
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.padding(
                    top = if (isPro) 16.dp else 0.dp
                ),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = username,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = email,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.NeurtalsAlphaL50),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            /*if (isPro) {
                Column(modifier = Modifier.height(50.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pro_label),
                        contentDescription = "pro",
                        modifier = Modifier
                            .padding(top = 6.dp, start = 4.dp)
                            .width(34.dp)
                            .height(20.dp),
                        tint = Color.Unspecified
                    )
                }
            }*/ // TODO TEST VERSION
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .padding(
                        top = if (isPro) 16.dp else 0.dp
                    )
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.NeurtalsAlphaL20)
                    )
                    .clickable { onSettings() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings), contentDescription = null,
                    tint = Color.Unspecified, modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

    }
}

@Composable
fun ProfileButton(
    modifier: Modifier = Modifier,
    containerColorId: Int,
    textColorId: Int,
    leftIconId: Int,
    leftIconSize: Dp,
    text: String,
    rightText: String = "",
    showRightIcon: Boolean,
    isClickable: Boolean = true,
    rightIconTintId: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(containerColorId))
            .then(if (isClickable) modifier.clickable { onClick() } else modifier)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(leftIconId), contentDescription = null,
            modifier = Modifier.size(leftIconSize), tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(textColorId),
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = rightText,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Right,
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        if (showRightIcon) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_next_gray),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colorResource(rightIconTintId)
            )
        }
    }
}

