package com.hydroguru.app.presentation.registration.enterName

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.registration.enterName.viewmodel.EnterNameContract
import com.hydroguru.app.presentation.registration.enterName.viewmodel.EnterNameViewModel
import com.hydroguru.app.ui.mvi.use

@Composable
fun EnterNameScreen(goBack: () -> Unit, onNext: () -> Unit) {
    val viewModel: EnterNameViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }

    var showDescription by remember { mutableStateOf(true) }
    var showTitle by remember { mutableStateOf(true) }

    var totalHeightPx by remember { mutableStateOf(0) }
    var contentHeight by remember { mutableStateOf(0.dp) }
    var titleHeight by remember { mutableStateOf(0.dp) }
    var descriptionHeight by remember { mutableStateOf(0.dp) }

    val density = LocalDensity.current

    val screenHeightPx = with(density) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }
    val imeHeightPx = WindowInsets.ime.getBottom(density)

    val availableHeight = with(density) { (screenHeightPx - imeHeightPx - 30).toDp() }

    val elementHeights = remember { mutableMapOf<Int, Int>() }

    val updateHeight: (key: Int, height: Int) -> Unit = { key, height ->
//        Log.d(
//            "ENTER_NAME_HEIGHT111","key: $key, height: ${with(density) { height.toDp() }}")
        elementHeights[key] = height
        val totalPx = elementHeights.values.sum()
        contentHeight = with(density) { totalPx.toDp() }
    }

    LaunchedEffect(contentHeight) {
        elementHeights.forEach {
            Log.d(
                "ENTER_NAME_HEIGHT111",
                "key: ${it.key}, height: ${with(density) { it.value.toDp() }}"
            )
        }
    }

    LaunchedEffect(contentHeight) {
        val totalWithAll = contentHeight
        val totalWithoutDescription = contentHeight - descriptionHeight
        val totalWithoutTitleAndDescription = contentHeight - (titleHeight + descriptionHeight)
        Log.d(
            "ENTER_NAME_HEIGHT",
            "contentHeight: $contentHeight, \ntitleHeight: $titleHeight, \ndescriptionHeight: $descriptionHeight, imeHeightPx: ${
                with(density) { imeHeightPx.toDp() }
            }, \n availableHeight: $availableHeight, \nscreenHeightPx: ${with(density) { screenHeightPx.toDp() }}"
        )

        when {
            totalWithAll <= availableHeight -> {
                showTitle = true
                showDescription = true
            }

            totalWithoutDescription <= availableHeight -> {
                showTitle = true
                showDescription = false
            }

            totalWithoutTitleAndDescription <= availableHeight -> {
                showTitle = false
                showDescription = false
            }

            else -> {
                showTitle = false
                showDescription = false
            }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .animateContentSize()
            .background(colorResource(R.color.ThemeRelatedBg2)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .onGloballyPositioned { updateHeight(1, it.size.height) }
        ) {
            ButtonBack { goBack() }
            Text(
                text = stringResource(id = R.string.setup_name_steps),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }

        Spacer(Modifier
            .height(18.dp)
            .onGloballyPositioned { updateHeight(8, it.size.height) })

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(43.dp))
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .onGloballyPositioned { updateHeight(2, it.size.height) }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(1f / 4f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(43.dp))
                    .background(colorResource(R.color.PrimaryColorPrimary))
            )
        }

        Spacer(Modifier
            .height(25.dp)
            .onGloballyPositioned { updateHeight(8, it.size.height) })

        AnimatedVisibility(showTitle) {
            Text(
                text = stringResource(R.string.setup_name_title),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(1000),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        updateHeight(3, coords.size.height)
                        titleHeight = with(density) { coords.size.height.toDp() }
                    }
            )
        }
        AnimatedVisibility(showDescription) {

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.setup_name_details),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .onGloballyPositioned { coords ->
                        updateHeight(4, coords.size.height)
                        descriptionHeight = with(density) { (coords.size.height + 10).toDp() }
                    },
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
        }

        Spacer(Modifier.weight(1f))

        InputNameTextField(
            modifier = Modifier.onGloballyPositioned { updateHeight(6, it.size.height) },
            state = state,
            event = event
        )

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(Modifier
                .weight(4f)
                .onGloballyPositioned { updateHeight(7, it.size.height) }
            ) {
                RoundedButton(
                    paddingValues = PaddingValues(
                        start = 24.dp,
                        top = 8.dp,
                        end = 24.dp,
                    ),
                    containerColorId = if (state.buttonEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedTertiary,
                    textColorId = if (state.buttonEnabled) R.color.white else R.color.ThemeRelatedSecondary,
                    text = stringResource(R.string.next),
                    height = if (contentHeight > (availableHeight)) with(density) { (screenHeightPx * 56 / 820f).toDp() } else 56.dp
                ) {
                    if (state.buttonEnabled) {
                        onNext()
                        event(EnterNameContract.Event.SaveName)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

        }

        Spacer(modifier = Modifier.height(24.dp).onGloballyPositioned {
            updateHeight(
                12,
                (it.size.height + with(density) { 24.dp.toPx() }.toInt())
            )
        })

        HorizontalDivider(
            thickness = 1.dp,
            color = colorResource(R.color.ThemeRelatedLines),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .clickable {
                    event(EnterNameContract.Event.OnSetupLaterClick)
                    onNext()
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Spacer(Modifier.size(24.dp))

            Text(
                text = stringResource(R.string.setup_name_skip),
                fontSize = 14.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Icon(
                painter = painterResource(R.drawable.ic_double_arrow_right),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .onGloballyPositioned {
                        updateHeight(
                            11,
                            (it.size.height + with(density) { 24.dp.toPx() }.toInt())
                        )
                    },
                tint = colorResource(R.color.ThemeRelatedSecondary)
            )
        }

        if (!isKeyboardOpen()) {
            Spacer(modifier = Modifier.height(bottomBarHeight))
        }

    }

}

@Composable
private fun InputNameTextField(
    modifier: Modifier = Modifier,
    state: EnterNameContract.State,
    event: (EnterNameContract.Event) -> Unit,
) {

    val focusRequester = FocusRequester()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }
    TextField(
        value = state.currentName,
        onValueChange = { event(EnterNameContract.Event.SetName(it)) },
        colors = TextFieldDefaults.colors().copy(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = if (state.currentName.isEmpty()) Color.Transparent else colorResource(
                R.color.ThemeRelatedContent
            )
        ),
        maxLines = 1,
        singleLine = true,
        placeholder = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.your_name),
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedTertiary),
                        textAlign = TextAlign.Center
                    )
                )
            }

        },
        textStyle = TextStyle(
            fontSize = 32.sp,
            fontFamily = FontFamily(Font(R.font.raleway_bold)),
            fontWeight = FontWeight(900),
            color = colorResource(R.color.ThemeRelatedContent),
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(
            autoCorrect = false,
            keyboardType = KeyboardType.Ascii,
            capitalization = KeyboardCapitalization.Words
        ),
        keyboardActions = KeyboardActions(
            onDone = { keyboardController?.hide() }
        ),
        modifier = modifier.focusRequester(focusRequester)
    )
}

@Composable
fun isKeyboardOpen(): Boolean {
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    return imeBottom > 0
}