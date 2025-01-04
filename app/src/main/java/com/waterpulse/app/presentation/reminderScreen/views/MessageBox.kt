package com.waterpulse.app.presentation.reminderScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton


@Composable
fun EditMessageDialog(
    currentMessage: String,
    onChangeMessage: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Dialog(
        onDismissRequest = {
            keyboardController?.hide()
            focusManager.clearFocus()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))

            ) {
                Text(
                    text = stringResource(R.string.message),
                    modifier = Modifier.padding(16.dp),
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(900),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
                HorizontalDivider(
                    color = colorResource(R.color.ThemeRelatedLines),
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp
                )

                TextField(
                    modifier = Modifier.padding(start = 3.dp),
                    value = currentMessage,
                    onValueChange = { onChangeMessage(it) },
                    colors = TextFieldDefaults.colors().copy(
                        focusedContainerColor = colorResource(R.color.ThemeRelatedMain),
                        unfocusedContainerColor = colorResource(R.color.ThemeRelatedMain),
                        focusedTextColor = colorResource(R.color.ThemeRelatedContent),
                        unfocusedTextColor = colorResource(R.color.ThemeRelatedContent),
                        cursorColor = colorResource(R.color.ThemeRelatedContent),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )

                Spacer(modifier = Modifier.height(30.dp))
            }
            Spacer(modifier = Modifier.height(22.dp))
            RoundedButton(
                text = stringResource(R.string.save),
                containerColorId = R.color.PrimaryColorPrimary,
                textColorId = R.color.white,
                paddingValues = PaddingValues(horizontal = 80.dp),
            ) {
                keyboardController?.hide()
                focusManager.clearFocus()
                onSave()
            }
        }
    }
}


@Composable
fun MessageBox(isPro: Boolean, currentText: String, isActive: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(if (isActive) R.color.ThemeRelatedMain else R.color.ThemeRelatedBG))
            .then(
                if (isActive) Modifier else Modifier.border(
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedMain),
                    shape = RoundedCornerShape(16.dp)
                )
            )
            .padding(16.dp)
    ) {
        val headerTextColor =
            colorResource(if (isActive) R.color.ThemeRelatedContent else R.color.ThemeRelatedSecondary)
        val bodyTextColor =
            colorResource(if (isActive) R.color.ThemeRelatedSecondary else R.color.ThemeRelatedTertiary)
        Row(
            modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Absolute.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.message),
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = headerTextColor,
                )
            )
            if (!isPro) {
                ProLabel(modifier = Modifier)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(
            color = colorResource(R.color.ThemeRelatedLines), modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp
        )
        Spacer(modifier = Modifier.height(14.dp))
        Column(modifier = Modifier
            .fillMaxWidth()
            .clickable { if (isActive && isPro) onClick() }) {
            Text(
                text = currentText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = headerTextColor,
                )
            )
            Text(
                text = if (isPro) stringResource(R.string.click_to_edit)
                else stringResource(R.string.you_need_pro_account_to_create_custom_messages),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = bodyTextColor,
                )
            )
        }
    }
}

