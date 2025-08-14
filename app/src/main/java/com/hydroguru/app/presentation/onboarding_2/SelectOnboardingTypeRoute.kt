package com.hydroguru.app.presentation.onboarding_2


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hydroguru.app.R
import com.hydroguru.app.presentation.login.DashedLine
import com.hydroguru.app.presentation.onboarding_2.components.LazyRowPager
import com.hydroguru.app.presentation.onboarding_2.components.OnboardingTypeButton
import com.hydroguru.app.presentation.onboarding_2.viewmodel.OnboardingContract
import com.hydroguru.app.presentation.onboarding_2.viewmodel.OnboardingViewModel
import com.hydroguru.app.ui.mvi.collectInLaunchedEffect
import com.hydroguru.app.ui.mvi.use

@Composable
fun SelectOnboardingTypeRoute(goToEnterWeightScreen: () -> Unit, goToEnterNameScreen: () -> Unit) {

    val viewModel: OnboardingViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)

    effect.collectInLaunchedEffect {
        when (it) {
            OnboardingContract.Effect.GoToPersonalizedSetup -> goToEnterNameScreen()
            OnboardingContract.Effect.GoToSetupQuickly -> goToEnterWeightScreen()
        }
    }

    SelectOnboardingTypeScreen(
        onSetupQuicklyClick = { event(OnboardingContract.Event.GoToSetupQuickly) },
        onPersonalizedSetupClick = { event(OnboardingContract.Event.GoToPersonalizedSetup) }
    )
}

@Composable
private fun SelectOnboardingTypeScreen(
    onSetupQuicklyClick: () -> Unit,
    onPersonalizedSetupClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colorResource(R.color.ThemeRelatedBg2))
            .statusBarsPadding()
    ) {
        Spacer(Modifier.weight(22f))

        Text(
            text = stringResource(R.string.take_control_of_your_hydration_today),
            color = colorResource(R.color.ThemeRelatedContent),
            fontSize = 32.sp,
            lineHeight = 42.sp,
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            fontWeight = FontWeight(800),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.weight(12f))

        Text(
            text = stringResource(R.string.boost_your_energy_focus_health_with_smart_hydration),
            color = colorResource(R.color.ThemeRelatedContent),
            fontSize = 16.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(700),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.weight(38f))

        LazyRowPager()

        Spacer(Modifier.weight(55f))

        Text(
            text = stringResource(R.string.choose_the_option_that_works_best_for_you),
            color = colorResource(R.color.ThemeRelatedSecondary),
            fontSize = 14.sp,
            fontWeight = FontWeight(600),
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.weight(12f))

        OnboardingTypeButton(
            backgroundColor = Color(0xFF058CFA),
            startIconId = R.drawable.ic_setup_quickly,
            headerText = stringResource(R.string.set_up_quickly),
            bodyText = stringResource(R.string.based_on_your_weight_only),
            onClick = onSetupQuicklyClick
        )

        Spacer(Modifier.height(14.dp))

        DashedLine(modifier = Modifier.padding(horizontal = 34.dp))

        Spacer(Modifier.height(14.dp))

        OnboardingTypeButton(
            backgroundColor = colorResource(R.color.ThemeRelatedContent),
            startIconId = R.drawable.ic_personalized_setup,
            headerText = stringResource(R.string.personalised_setup),
            bodyText = stringResource(R.string.enter_your_age_weight),
            textColor= colorResource(R.color.ThemeRelatedMain),
            onClick = onPersonalizedSetupClick
        )

        Spacer(modifier = Modifier.weight(45f))

        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}