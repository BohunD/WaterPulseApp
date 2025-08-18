package com.hydroguru.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.hydroguru.app.R

@Composable
fun EditMessageDialog(
    header: String,
    currentMessage: String,
    buttonEnabled: Boolean,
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
                    text = header,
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
                    singleLine = true,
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
                text = stringResource(R.string.reminder_btn_save),
                containerColorId = if(buttonEnabled) R.color.PrimaryColorPrimary else {R.color.ThemeRelatedTertiary},
                textColorId = if(buttonEnabled) R.color.white else R.color.ThemeRelatedSecondary,
                paddingValues = PaddingValues(horizontal = 80.dp),
            ) {
                if (buttonEnabled) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onSave()
                }
            }
        }
    }
}