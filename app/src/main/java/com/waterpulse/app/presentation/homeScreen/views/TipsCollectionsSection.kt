package com.waterpulse.app.presentation.homeScreen.views

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter.Blur
import android.graphics.Paint
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.Log
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.skydoves.cloudy.cloudy
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.TipInfo
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Composable
fun TipsCollectionsSection(itemsList: List<TipInfo>, onClick: (TipInfo) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(22.dp))
        Text(
            modifier = Modifier.padding(start = 16.dp),
            text = stringResource(R.string.daily_tips),
            style = TextStyle(
                fontSize = 24.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(Modifier.height(14.dp))
        LazyRow(modifier = Modifier.fillMaxWidth()) {
            item {
                Spacer(Modifier.width(16.dp))
            }
            items(itemsList) {
                TipsLazyRowItem(it) {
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
fun TipsLazyRowItem(item: TipInfo, onClick: () -> Unit) {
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
        val context = LocalContext.current
        val painter1 = rememberAsyncImagePainter(
            model = ImageRequest.Builder(LocalContext.current)
                .data(item.mainImage)
                .diskCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(CachePolicy.ENABLED)
                .build(),
        )
        Box(Modifier.fillMaxSize() .then(
            if (item.isLocked)
                Modifier            .cloudy()
            else Modifier

        )) {

            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    ,
                painter = painter1, contentDescription = null,
                contentScale = ContentScale.FillHeight
            )
        }



        if (item.isLocked) {
            val timeLeftState = remember { mutableStateOf(getUnlockTimeLeft(item.unlockDateTime)) }

            LaunchedEffect(item.unlockDateTime) {
                while (true) {
                    getUnlockTimeLeft(item.unlockDateTime).also { timeLeftState.value = it }
                    delay(1000L)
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
                    text = stringResource(R.string.unlock_in),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.white),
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
                        text = stringResource(R.string.i_can_t_wait),
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 27.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.white),
                        )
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
            "00:00:00"
        }
    } ?: "00:00:00"

    return remainingTime
}

