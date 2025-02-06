package com.waterpulse.app.presentation.homeScreen.views

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.TipInfo


@Composable
fun TipsCollectionsSection(itemsList: List<TipInfo>,  onClick:(TipInfo)->Unit) {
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
            items(itemsList){
                TipsLazyRowItem(it){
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
fun TipsLazyRowItem(item: TipInfo,  onClick: () -> Unit) {
    Box(
        modifier = Modifier.height(130.dp).clip(RoundedCornerShape(12.dp)).border(
            shape = RoundedCornerShape(12.dp), width = 2.dp, color =
            /*if (item.hasUnviewedTips) colorResource(R.color.RedGoogleBtn) else*/ colorResource(R.color.ThemeRelatedLines)
        )
            .clickable { onClick() }
            .background(Color.Transparent).padding(7.dp)
    ){
        val painter1 = rememberAsyncImagePainter(
            model = ImageRequest.Builder(LocalContext.current)
                .data(item.mainImage)
                .diskCachePolicy(CachePolicy.ENABLED) // Включаем кеширование
                .networkCachePolicy(CachePolicy.ENABLED) // Разрешаем загрузку из сети
                .build(),
            onSuccess = {
                Log.i("MYTAG1", "BasicContentCard: Success!")
            },
            onError = { error ->
                Log.e("MYTAG2", "BasicContentCard: Error - ${error.result.throwable}")
            }
        )


        Image(modifier = Modifier.clip(RoundedCornerShape(5.dp)).aspectRatio(98/124f),
            painter = painter1, contentDescription = null,
            contentScale = ContentScale.FillHeight
        )
    }
}