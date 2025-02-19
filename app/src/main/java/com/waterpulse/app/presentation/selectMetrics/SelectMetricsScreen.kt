package com.waterpulse.app.presentation.selectMetrics

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.auth.FacebookAuthHelper
import com.waterpulse.app.auth.GoogleAuthHelper
import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.models.WeightMeasure
import com.waterpulse.app.presentation.common.EditMessageDialog
import com.waterpulse.app.presentation.common.LoadingAnimation
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.waterpulse.app.presentation.login.lightGradientBackground
import com.waterpulse.app.presentation.profileSettings.viewmodel.ProfileSettingsContract
import com.waterpulse.app.presentation.profileSettings.viewmodel.ProfileSettingsContract.Event
import com.waterpulse.app.presentation.profileSettings.viewmodel.ProfileSettingsViewModel
import com.waterpulse.app.presentation.profileSettings.views.DeleteAccountDialog
import com.waterpulse.app.presentation.profileSettings.views.StartFromBeginningDialog
import com.waterpulse.app.presentation.selectMetrics.viewmodel.SelectMetricsContract
import com.waterpulse.app.presentation.selectMetrics.viewmodel.SelectMetricsViewModel
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use

@Composable
fun SelectMetricsScreen(onNext: () -> Unit) {
    val context = LocalContext.current
    val waterMetricsMap = Constants.getWaterMetricsMap(context)
    val weightMetricsMap = Constants.getWeightMetricsMap(context)
    val timeFormatMap = Constants.getTimeFormatMap(context)
    val viewModel: SelectMetricsViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    effect.collectInLaunchedEffect {
        when (it) {
            is SelectMetricsContract.Effect.OpenNextScreen -> {
                onNext()
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .lightGradientBackground()
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val statusBarHeight = with(LocalDensity.current) {
                WindowInsetsCompat.toWindowInsetsCompat(
                    androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                ).systemWindowInsetTop.toDp()
            }
            val bottomBarHeight = with(LocalDensity.current) {
                WindowInsetsCompat.toWindowInsetsCompat(
                    androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                ).systemWindowInsetBottom.toDp()
            }

            Spacer(Modifier.height(statusBarHeight + 33.dp))
            Icon(
                painter = painterResource(R.drawable.ic_calculator),
                contentDescription = null, tint = Color.Unspecified,
                modifier = Modifier
                    .padding(1.dp)
                    .size(40.dp)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = stringResource(R.string.what_will_work_better_for_you),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 15.dp)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "Please select metrics",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center
                )
            )
            Spacer(Modifier.height(52.dp))

            val annotatedStringWater = buildAnnotatedString {
                append(stringResource(R.string.measure))
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.ThemeRelatedContent)
                    )
                ) {
                    append(stringResource(R.string.water))
                }
                append(stringResource(R.string.with))
            }
            Text(
                text = annotatedStringWater,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center
                )
            )
            Spacer(Modifier.height(13.dp))

            MetricsSwitch(
                leftOption = waterMetricsMap[WaterMeasure.LITERS] ?: Pair("", ""),
                rightOption = waterMetricsMap[WaterMeasure.OUNCES] ?: Pair("", ""),
                selectedOption = waterMetricsMap[state.selectedWaterMeasure] ?: Pair("", "")
            ) { pair ->
                waterMetricsMap.entries.find { it.value == pair }?.key?.let {
                    SelectMetricsContract.Event.SelectWaterMeasure(
                        measure = it
                    )
                }?.let {
                    event(
                        it
                    )
                }
            }


            val annotatedStringWeight = buildAnnotatedString {
                append(stringResource(R.string.measure))
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.ThemeRelatedContent)
                    )
                ) {
                    append(stringResource(R.string.weight))
                }
                append(stringResource(R.string.with))
            }
            Spacer(Modifier.height(24.dp))

            Text(
                text = annotatedStringWeight,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.height(13.dp))

            MetricsSwitch(
                leftOption = weightMetricsMap[WeightMeasure.KILOGRAMS] ?: Pair("", ""),
                rightOption = weightMetricsMap[WeightMeasure.POUNDS] ?: Pair("", ""),
                selectedOption = weightMetricsMap[state.selectedWeightMeasure] ?: Pair("", "")
            ) { pair ->
                weightMetricsMap.entries.find { it.value == pair }?.key?.let {
                    SelectMetricsContract.Event.SelectWeightMeasure(
                        measure = it
                    )
                }?.let {
                    event(
                        it
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.time_format),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.height(13.dp))

            MetricsSwitch(
                leftOption = timeFormatMap[TimeFormat.TWENTY_FOUR] ?: Pair("", ""),
                rightOption = timeFormatMap[TimeFormat.TWELVE] ?: Pair("", ""),
                selectedOption = timeFormatMap[state.selectedTimeFormat] ?: Pair("", "")
            ) { pair ->
                timeFormatMap.entries.find { it.value == pair }?.key?.let {
                    SelectMetricsContract.Event.SelectTimeFormat(
                        timeFormat = it
                    )
                }?.let {
                    event(
                        it
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            RoundedButton(
                text = stringResource(R.string.next),
                containerColorId = R.color.PrimaryColorPrimary,
                textColorId = R.color.white,
                paddingValues = PaddingValues(top = 30.dp),
                buttonWidth = 190.dp
            ) {
                event(SelectMetricsContract.Event.SaveData)
            }
            Spacer(Modifier.height(bottomBarHeight+32.dp))

        }
    }
}

@Composable
private fun MetricsSwitch(
    leftOption: Pair<String, String>,
    rightOption: Pair<String, String>,
    selectedOption: Pair<String, String>,
    onClick: (Pair<String, String>) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(55.dp))
            .background(color = colorResource(R.color.ThemeRelatedLines))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically

    ) {
        Column(
            modifier = Modifier
                .weight(0.9f)
                .height(64.dp)
                .then(
                    if (selectedOption == leftOption) {
                        Modifier.shadow(
                            shape = RoundedCornerShape(400.dp),
                            elevation = 10.dp,
                            spotColor = Color.Black,
                            ambientColor = Color.Black
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(RoundedCornerShape(400.dp))
                .border(
                    shape = RoundedCornerShape(400.dp),
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines)
                )
                .then(
                    if (selectedOption == leftOption) {
                        Modifier.background(color = colorResource(R.color.ThemeRelatedMain))
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    onClick(leftOption)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = leftOption.first,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = leftOption.second,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                )
            )
        }
        Spacer(Modifier.weight(0.1f))
        Column(
            modifier = Modifier
                .weight(0.9f)
                .height(64.dp)
                .then(
                    if (selectedOption == rightOption) {
                        Modifier.shadow(
                            shape = RoundedCornerShape(400.dp),
                            elevation = 10.dp,
                            spotColor = Color.Black,
                            ambientColor = Color.Black
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(RoundedCornerShape(400.dp))
                .border(
                    shape = RoundedCornerShape(400.dp),
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines)
                )
                .then(
                    if (selectedOption == rightOption) {
                        Modifier.background(color = colorResource(R.color.ThemeRelatedMain))
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    onClick(rightOption)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = rightOption.first,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = rightOption.second,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                )
            )
        }
    }
}

@Preview
@Composable
private fun SelectMetricsPreview() {
    SelectMetricsScreen { }
}