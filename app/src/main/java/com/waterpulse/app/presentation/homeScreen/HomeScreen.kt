package com.waterpulse.app.presentation.homeScreen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenViewModel
import com.waterpulse.app.presentation.homeScreen.views.TodayIntakeCircle
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.use

@Composable
fun HomeScreen() {
    val viewModel: HomeScreenViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val gradientBgColors =
        listOf(colorResource(R.color.GradientFullBlue1), colorResource(R.color.GradientFullBlue2))
    LaunchedEffect(Unit) {
        event(Event.GetInfoFromDB)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .gradientBackground(gradientBgColors, angle = 270f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TodayIntakeCircle(state.currentIntake, state.goalIntake, state.animationPercentage)
        Spacer(modifier = Modifier.height(20.dp))
        var selectedIntake by remember { mutableIntStateOf(0) }
        IntakeCarousel(state.defaultIntakeVolume) {
            selectedIntake = it
        }
        Spacer(modifier = Modifier.size(20.dp))
        ButtonsRow(
            showBackBtn = !state.backButtonLocked,
            isDefaultVolumeSelected = state.defaultIntakeVolume == selectedIntake,
            onBackBtnClicked = {event(Event.ClickBack)},
            onPlusBtnClicked = { event(Event.AddWaterIntake(selectedIntake)) },
            onLockButtonClicked = { event(Event.LockDefaultWaterIntake(selectedIntake)) })
    }

}

@Composable
fun ButtonsRow(
    showBackBtn: Boolean,
    isDefaultVolumeSelected: Boolean,
    onBackBtnClicked: () -> Unit,
    onPlusBtnClicked: () -> Unit,
    onLockButtonClicked: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if(showBackBtn) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.IconLightBlue))
                    .clickable { onBackBtnClicked() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            }
        }else{
            Spacer(modifier = Modifier.size(64.dp))
        }
        Spacer(modifier = Modifier.width(1.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onPlusBtnClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
        Spacer(modifier = Modifier.width(1.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.IconLightBlue))
                .clickable { onLockButtonClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lock_rounded),
                contentDescription = null,
                tint = if(isDefaultVolumeSelected) colorResource(R.color.RedGoogleBtn) else colorResource(R.color.IconLightBlue)
            )
        }
    }
}


@Composable
fun IntakeCarousel(defaultIntake: Int, onSelectIntake: (Int) -> Unit) {
    Log.d("CAROUSEL", defaultIntake.toString())
    val intakeValues = listOf(150, 250, 350, 500)
    val defaultPage = intakeValues.indexOf(defaultIntake).coerceAtLeast(0)

    val pagerState = rememberPagerState(
        initialPage = defaultPage,
        pageCount = { intakeValues.size }
    )

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = (LocalConfiguration.current.screenWidthDp * 0.35).dp)
    ) { page ->
        val isSelected = pagerState.currentPage == page

        LaunchedEffect(isSelected) {
            if (isSelected) {
                onSelectIntake(intakeValues[page])
            }
        }

        val fontSize = if (isSelected) 24.sp else 20.sp
        val font = if (isSelected) Font(R.font.nunito_bold) else Font(R.font.nunito)
        val fontColor = if (isSelected) colorResource(R.color.white) else colorResource(R.color.NeurtalsAlphaL30)

        Text(
            text = intakeValues[page].toString() + stringResource(R.string.ml),
            fontSize = fontSize,
            fontFamily = FontFamily(font),
            color = fontColor,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
        )
    }

}


