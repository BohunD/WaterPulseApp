package com.waterpulse.app.presentation.profileScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.CloseButtonRounded
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.login.lightGradientBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginBottomSheet(
    onDismiss: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    onContinueWithFacebook: () -> Unit,
) {
    val bottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden })
    ModalBottomSheet(
        sheetState = bottomSheetState,
        onDismissRequest = { onDismiss() },
        containerColor = colorResource(R.color.MainBG),
        scrimColor = Color.Black.copy(alpha = 0.9f),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .lightGradientBackground(whiteParts = 3)
                .padding(start = 16.dp, end = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(25.dp))
            Box(Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(R.drawable.ic_logo_smile), contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .height(69.dp)
                        .width(58.dp)
                )
                CloseButtonRounded(
                    modifier = Modifier.align(Alignment.TopEnd),
                    paddingValues = PaddingValues(end = 8.dp)
                ) { onDismiss() }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Login to your account",
                style = TextStyle(
                    fontSize = 50.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.height(33.dp))

            RoundedButton(
                text = stringResource(R.string.continue_with_google),
                iconId = R.drawable.ic_google,
                containerColorId = R.color.RedGoogleBtn,
                textColorId = R.color.white,
                paddingValues = PaddingValues(),
                iconWidth = 20.dp,
                iconHeight = 20.5.dp,
                iconPaddingStart = 26.dp
            ) {
                onContinueWithGoogle()
                onDismiss()
            }

            RoundedButton(
                text = stringResource(R.string.continue_with_facebook),
                iconId = R.drawable.ic_facebook,
                containerColorId = R.color.BlueFacebookBtn,
                textColorId = R.color.white,
                paddingValues = PaddingValues(top = 16.dp, bottom = 64.dp),
                iconHeight = 22.dp,
                iconWidth = 12.dp,
                iconPaddingStart = 30.dp
            ) {
                onContinueWithFacebook()
                onDismiss()
            }

        }
    }
}
