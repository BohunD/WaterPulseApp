package com.waterpulse.app.presentation.tips

import android.util.Log
import android.view.View
import android.view.ViewGroup.OnHierarchyChangeListener
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.google.android.gms.ads.nativead.AdChoicesView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.tips.viewmodel.TipsContract
import com.waterpulse.app.presentation.tips.viewmodel.TipsViewModel
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.delay
import java.time.LocalDate


private const val AD = "AD"

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TipsScreen(
    mainActivityViewModel: MainActivityViewModel,
    tip: TipInfo,
    onHide: () -> Unit,
) {
    val context = LocalContext.current
    val inflater = android.view.LayoutInflater.from(context)
    val adView = inflater.inflate(R.layout.native_ad_layout, null) as NativeAdView
    val nativeAd by mainActivityViewModel.nativeAd.collectAsState()
    val viewModel = hiltViewModel<TipsViewModel>()
    val (state, event, effect) = use(viewModel)
    LaunchedEffect(Unit) {
        event(TipsContract.Event.SetTip(tip))
        event(TipsContract.Event.GetInfoFromDb)
    }

    var progress by remember { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }

    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }

    if (state.tipImagesList.isNotEmpty()) {


        var currentImageIndex by remember {
            mutableStateOf(0)
        }

        LaunchedEffect(currentImageIndex, isPaused) {
            while (progress < 100f) {
                if (isPaused) {
                    delay(50L)
                    continue
                }
                delay(50L)
                progress += 1f
            }

            if (currentImageIndex < state.tipImagesList.size - 1) {
                currentImageIndex++
                progress = 0f
            } else {
                event(TipsContract.Event.GetNextTip)

            }
        }
        effect.collectInLaunchedEffect {
            when (it) {
                TipsContract.Effect.HideTip -> onHide()
                TipsContract.Effect.SetNextTip -> {
                    currentImageIndex = 0
                    progress = 0f
                }
            }
        }

        val bottomBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetBottom.toDp()
        }
        AnimatedContent(
            targetState = state.currentTip?.id,
            transitionSpec = {
                slideInHorizontally(initialOffsetX = { it }) with
                        slideOutHorizontally(targetOffsetX = { -it })
            },
            label = "TipTransition",

        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isPaused = true
                                tryAwaitRelease()
                                isPaused = false
                            },
                            onTap = { offset ->
                                if (offset.x < size.width / 5) {
                                    if (currentImageIndex > 0) {
                                        currentImageIndex--
                                        progress = 0f
                                    }
                                } else if (offset.x > size.width - size.width / 5) {
                                    if (currentImageIndex < state.tipImagesList.lastIndex) {
                                        currentImageIndex++
                                        progress = 0f
                                    } else {
                                        event(TipsContract.Event.GetNextTip)


                                    }
                                }
                            }
                        )


                    }
            ) {
                Spacer(Modifier.height(statusBarHeight))
                Spacer(Modifier.height(30.dp))
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                ) {
                    state.tipImagesList.indices.forEach { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.dp)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(if (index < currentImageIndex) Color.White else Color.Gray)
                        ) {
                            if (index == currentImageIndex) {
                                Box(
                                    modifier = Modifier
                                        .height(2.dp)
                                        .fillMaxWidth(progress / 100f)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (state.tipImagesList[currentImageIndex] == AD) {
                        nativeAd?.let { ad ->
                            NativeAdView(adView, ad)
                        }
                    } else {
                        AsyncImage(
                            model = state.tipImagesList[currentImageIndex],
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(32.dp)),
                            contentScale = ContentScale.FillHeight
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .clickable { onHide() },
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            painter = painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier
                                .size(44.dp)
                                .padding(6.dp)
                        )
                    }

                }
                Spacer(modifier = Modifier.height(23.dp))
                if (state.tipImagesList[currentImageIndex] != AD) {
                    Row(
                        modifier = Modifier
                            .padding(start = 21.dp, end = 39.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AsyncImage(
                            model = state.currentTip?.mainImage,
                            modifier = Modifier
                                .height(54.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            contentDescription = null,
                            contentScale = ContentScale.FillHeight
                        )
                        Spacer(modifier = Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = LocalDate.now().toString(),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontFamily = FontFamily(Font(R.font.sf_pro)),
                                    fontWeight = FontWeight(590),
                                    color = Color(0x80FFFFFF),
                                )
                            )
                            Text(
                                text = state.currentTip?.title ?: "",
                                style = TextStyle(
                                    fontSize = 20.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFFFFFFFF),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(25.dp))
                            Icon(painter = painterResource(R.drawable.ic_share),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(28.dp)
                                    .padding(1.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        //onShare()
                                    })


                    }
                }
                Spacer(Modifier.height(bottomBarHeight + 30.dp))

            }
        }
    }
}

@Composable
private fun BoxScope.NativeAdView(
    adView: NativeAdView,
    ad: NativeAd,
) {
    AndroidView(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .align(Alignment.Center)
            .fillMaxWidth(),
        factory = { context ->
            adView.headlineView = adView.findViewById(R.id.ad_headline)
            (adView.headlineView as TextView).text = ad.headline

            adView.mediaView = adView.findViewById(R.id.ad_media)
            adView.mediaView?.setOnHierarchyChangeListener(object : OnHierarchyChangeListener {
                override fun onChildViewAdded(parent: View, child: View) {
                    if (child is ImageView) {
                        child.adjustViewBounds = true
                    }
                }

                override fun onChildViewRemoved(parent: View, child: View) {}
            })
            adView.mediaView?.setMediaContent(ad.mediaContent)

            adView.iconView = adView.findViewById(R.id.ad_icon)
            ad.icon?.let { icon ->
                (adView.iconView as ImageView).setImageDrawable(icon.drawable)
                adView.iconView?.visibility = View.VISIBLE
            } ?: run {
                adView.iconView?.visibility = View.GONE
            }

            adView.bodyView = adView.findViewById(R.id.ad_body)
            ad.body?.let {
                (adView.bodyView as TextView).text = it
                adView.bodyView?.visibility = View.VISIBLE
            } ?: run {
                adView.bodyView?.visibility = View.GONE
            }


            adView.findViewById<RatingBar>(R.id.ad_stars)?.let { ratingBar ->
                if (ad.starRating != null) {
                    ratingBar.rating = ad.starRating!!.toFloat()
                    ratingBar.visibility = View.VISIBLE
                } else {
                    ratingBar.visibility = View.GONE
                }
            }

            adView.callToActionView = adView.findViewById(R.id.btn_install)
            adView.callToActionView?.let { button ->
                (button as TextView).text = ad.callToAction
                button.visibility = View.VISIBLE
            }

            val adChoicesView = AdChoicesView(context)
            adView.setAdChoicesView(adChoicesView)

            adView.setNativeAd(ad)
            adView
        },
    )
}
