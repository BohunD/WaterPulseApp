package com.hydroguru.app.presentation.welcomePage

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.CloseButtonRounded
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectLanguageBottomSheet(
    currentLanguagesList: List<LanguageModel>,
    currentQuery: String,
    selectedLanguage: LanguageModel,
    onDismiss: () -> Unit,
    onSelectLanguage: (language: LanguageModel) -> Unit,
    onChangeQuery: (query: String) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var shouldClose by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    LaunchedEffect(shouldClose) {
        if(shouldClose) {
            keyboardController?.hide()
            delay(100)
            onDismiss()
        }
    }
    ModalBottomSheet(
        sheetState = bottomSheetState,
        onDismissRequest = {
            shouldClose = true
                           },
        containerColor = colorResource(R.color.MainBG),
        scrimColor = Color.Black.copy(alpha = 0.9f),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.9f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .padding(start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.select_language_title),
                    fontSize = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    color = colorResource(R.color.ThemeRelatedContent)
                )

                CloseButtonRounded(
                    paddingValues = PaddingValues()
                ) {
                    keyboardController?.hide()
                    onDismiss()
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            SearchTextField(
                value = currentQuery,
                onValueChange = onChangeQuery,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(currentLanguagesList, key = { it.languageCode }) {
                    val isSelected = it == selectedLanguage

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectLanguage(it) })
                        ) {
                            Text(
                                text = it.displayName,
                                fontFamily = FontFamily(Font(if (isSelected) R.font.nunito_bold else R.font.nunito)),
                                color = colorResource(R.color.ThemeRelatedContent)
                            )

                            Spacer(Modifier.weight(1f))

                            AnimatedVisibility(isSelected) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_checkmark),
                                    tint = Color.Unspecified,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        HorizontalDivider(
                            thickness = 1.dp,
                            modifier = Modifier.fillMaxWidth(),
                            color = colorResource(R.color.ThemeRelatedLines)
                        )

                        Spacer(Modifier.height(16.dp))

                    }
                }

            }
            Spacer(Modifier.height(92.dp))
        }
    }
}

@Composable
fun SearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.selete_language_search_placeholder),
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Transparent)
            .border(
                width = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.size(8.dp))

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 16.sp,
                    color = colorResource(R.color.ThemeRelatedContent)
                ),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color.Gray.copy(alpha = 0.6f),
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
