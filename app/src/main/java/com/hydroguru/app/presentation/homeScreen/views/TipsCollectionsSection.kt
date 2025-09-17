package com.hydroguru.app.presentation.homeScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.skydoves.cloudy.cloudy
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.TipInfo
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val NO_TIME_LEFT = "00:00:00"

@Composable
fun TipsCollectionsSection(
    itemsList: List<TipInfo>,
    onUpdateTips: () -> Unit,
    onClick: (TipInfo) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(22.dp))
        Text(
            modifier = Modifier.padding(start = 16.dp),
            text = stringResource(R.string.home_daily_tips_title),
            style = TextStyle(
                fontSize = 24.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(Modifier.height(14.dp))
        LazyRow(modifier = Modifier.fillMaxWidth()) {
            item {
                Spacer(Modifier.width(16.dp))
            }
            items(itemsList) {
                TipsLazyRowItem(it, onUpdateTips = onUpdateTips) {
                    onClick(it)
                }

                Spacer(modifier = Modifier.width(8.dp))
            }
            item {
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}


@Composable
fun TipsLazyRowItem(item: TipInfo, onUpdateTips: () -> Unit, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(130.dp)
            .aspectRatio(98 / 124f)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (!item.isLocked) {

                    Modifier
                        .border(
                            shape = RoundedCornerShape(12.dp), width = 2.dp, color =
                                if (item.isViewed) colorResource(R.color.ThemeRelatedLines) else colorResource(
                                    R.color.RedGoogleBtn
                                )
                        )
                        .padding(7.dp)
                } else
                    Modifier

            )
            .clickable { onClick() }

    ) {
        Box(
            Modifier
                .fillMaxSize()
                .then(
                    if (item.isLocked)
                        Modifier.cloudy(radius = 60)
                    else Modifier

                )
        ) {

            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.mainImage)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .networkCachePolicy(CachePolicy.ENABLED)
                    .build(),
                error = painterResource(R.drawable.tip_placeholder),
                placeholder = painterResource(R.drawable.tip_placeholder),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp)),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )
        }



        if (item.isLocked) {
            val timeLeftState = remember { mutableStateOf(getUnlockTimeLeft(item.unlockDateTime)) }

            LaunchedEffect(item.unlockDateTime) {
                while (true) {
                    getUnlockTimeLeft(item.unlockDateTime).also { timeLeftState.value = it }
                    delay(1000L)
                    if (getUnlockTimeLeft(item.unlockDateTime) == NO_TIME_LEFT) {
                        getUnlockTimeLeft(item.unlockDateTime).also { timeLeftState.value = it }
                        onUpdateTips()
                        break
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.weight(22f))
                Icon(
                    painter = painterResource(R.drawable.ic_timer),
                    contentDescription = null,
                    modifier = Modifier
                        .size(25.dp)
                        .padding(1.dp),
                    tint = colorResource(R.color.white)
                )
                Spacer(Modifier.weight(12f))
                Text(
                    text = stringResource(R.string.tips_unlock_in),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.white),
                        textAlign = TextAlign.Center
                    )
                )
                Text(
                    text = timeLeftState.value,
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.white),
                    )
                )
                Spacer(Modifier.weight(5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorResource(R.color.PrimaryColorPrimary))
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play),
                        contentDescription = null,
                        tint = colorResource(R.color.white),
                        modifier = Modifier
                            .size(18.dp)
                            .padding(1.dp)
                    )
                    Text(
                        text = stringResource(R.string.tips_i_can_t_wait),
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 27.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.white),
                        ),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                }
            }
        }
    }
}


fun getUnlockTimeLeft(unlockTime: String?): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    val unlockDateTime = try {
        LocalDateTime.parse(unlockTime, formatter)
    } catch (e: Exception) {
        null
    }

    val remainingTime = unlockDateTime?.let {
        val now = LocalDateTime.now()
        if (now.isBefore(it)) {
            val duration = Duration.between(now, it)
            val hours = duration.toHours()
            val minutes = (duration.toMinutes() % 60)
            val seconds = (duration.seconds % 60)
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            NO_TIME_LEFT
        }
    } ?: NO_TIME_LEFT

    return remainingTime
}

@Composable
private fun TipsPlaceholder() {
    Box(modifier = Modifier
        .fillMaxSize()
        .background(colorResource(R.color.TipsPlaceholderMain))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(colorResource(R.color.TipsPlaceholderLight),
                        colorResource(R.color.TipsPlaceholderMain)
                        )
                    )
                )
        )
        Icon(painter = painterResource(R.drawable.ic_logo_smile_gray),
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center).size(43.dp),
            tint = colorResource(R.color.TipsPlaceholderIcon)
        )
    }
}
