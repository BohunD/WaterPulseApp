package com.hydroguru.app.presentation.tips

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Outline
import android.graphics.PorterDuff
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.OnHierarchyChangeListener
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.google.android.gms.ads.nativead.AdChoicesView
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.domain.models.SharePlace
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.presentation.joinPro.shimmerEffect
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.tips.viewmodel.AD
import com.hydroguru.app.presentation.tips.viewmodel.TipsContract
import com.hydroguru.app.presentation.tips.viewmodel.TipsViewModel
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.ui.mvi.collectInLaunchedEffect
import com.hydroguru.app.ui.mvi.use
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.ShimmerTheme
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TipsScreen(
    mainActivityViewModel: MainActivityViewModel,
    tip: TipInfo,
    onHide: () -> Unit,
) {
    val context = LocalContext.current
    var adViewDuration by remember { mutableStateOf<Float?>(null) }

    val nativeAd by mainActivityViewModel.nativeAdBig.collectAsState()
    val nativeAdLoaded by mainActivityViewModel.isNativeAdLoadedBig.collectAsState()
    val viewModel = hiltViewModel<TipsViewModel>()
    val (state, event, effect) = use(viewModel)
    LaunchedEffect(Unit) {
        event(TipsContract.Event.SetTip(tip))
        event(TipsContract.Event.GetInfoFromDb)
    }
    var progress by remember { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }

    val statusBarHeight =
        with(LocalDensity.current) {
            WindowInsetsCompat
                .toWindowInsetsCompat(
                    LocalView.current.rootView.rootWindowInsets,
                ).systemWindowInsetTop
                .toDp()
        }

    if (state.tipImagesList.isNotEmpty()) {
        var currentImageIndex by remember {
            mutableStateOf(0)
        }

        LaunchedEffect(currentImageIndex, isPaused) {

            val durationMillis = 5000L

            val stepTime = 50L
            val totalSteps = durationMillis / stepTime

            while (progress < 100f) {
                if (isPaused) {
                    delay(stepTime)
                    continue
                }
                delay(stepTime)
                progress += 100f / totalSteps
            }
            if (currentImageIndex == 1 && !state.isProUser) {

            } else {
                if (currentImageIndex < state.tipImagesList.size - 1) {
                    currentImageIndex++
                    progress = 0f
                    adViewDuration = null
                } else {
                    event(TipsContract.Event.GetNextTip)
                }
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

        val bottomBarHeight =
            with(LocalDensity.current) {
                WindowInsetsCompat
                    .toWindowInsetsCompat(
                        LocalView.current.rootView.rootWindowInsets,
                    ).systemWindowInsetBottom
                    .toDp()
            }
        AnimatedContent(
            targetState = state.currentTip,
            transitionSpec = {
                slideInHorizontally(initialOffsetX = { it }) with
                        slideOutHorizontally(targetOffsetX = { -it })
            },
            label = "TipTransition",
        ) { currentTip ->
            Column(
                modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = { offset ->
                                val pressStartTime = System.currentTimeMillis()

                                isPaused = true
                                tryAwaitRelease()
                                isPaused = false

                                val pressDuration = System.currentTimeMillis() - pressStartTime
                                if (pressDuration <= 500) {
                                    if (offset.x < size.width / 5) {
                                        if (currentImageIndex > 0) {
                                            if (state.tipImagesList[currentImageIndex - 1] == AD && !nativeAdLoaded)
                                                currentImageIndex -= 2
                                            else
                                                currentImageIndex -= 1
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
                            },
                        )
                    },
            ) {
                Spacer(Modifier.height(statusBarHeight))
                Spacer(Modifier.height(30.dp))
                Row(
                    modifier =
                    Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                ) {
                    state.tipImagesList.indices.forEach { index ->
                        Box(
                            modifier =
                            Modifier
                                .weight(1f)
                                .height(2.dp)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(if (index < currentImageIndex) Color.White else Color.Gray),
                        ) {
                            if (index == currentImageIndex) {
                                Box(
                                    modifier =
                                    Modifier
                                        .height(2.dp)
                                        .fillMaxWidth(progress / 100f)
                                        .background(Color.White),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    LaunchedEffect(currentImageIndex) {
                        if (currentImageIndex == 2 && !state.isProUser) {
                            mainActivityViewModel.loadNativeAdBig()
                        }
                    }
                    if (state.tipImagesList[currentImageIndex] == AD) {
                        Box(
                            modifier =
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color(0xFF01203A))
                        ) {
                            Text(
                                text = stringResource(R.string.sponsored_4s),
                                style =
                                TextStyle(
                                    fontSize = 13.47.sp,
                                    lineHeight = 26.94.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(700),
                                    color = Color(0xFFFFFFFF),
                                ),
                                modifier = Modifier.padding(start = 15.dp, top = 25.dp),
                            )
                        }
                        LaunchedEffect(Unit) {
                            if (!nativeAdLoaded)
                                currentImageIndex += 1
                        }
                    } else {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(state.tipImagesList[currentImageIndex])
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .networkCachePolicy(CachePolicy.ENABLED)
                                .build(),
                            contentDescription = null,
                            modifier =
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(32.dp)),
                            contentScale = ContentScale.FillBounds,
                        )
                    }
                    val inflater = LayoutInflater.from(context)
                    val adView = inflater.inflate(R.layout.native_ad_layout, null) as NativeAdView
                    if (state.tipImagesList[currentImageIndex] == AD) {
                        var showAd by remember { mutableStateOf(false) }
                        LaunchedEffect(currentImageIndex) {
                            delay(1500)
                            showAd = true
                            mainActivityViewModel.useNativeAdBig()
                            mainActivityViewModel.trackAdShown(
                                AnalyticsEvent.AdPlace.TIPS_SCREEN,
                                AnalyticsEvent.AdType.NATIVE
                            )
                        }
                        DisposableEffect(currentImageIndex) {
                            onDispose {
                                mainActivityViewModel.loadNativeAdBig()
                            }
                        }
                        if (showAd) {
                            nativeAd?.let { ad ->
                                NativeAdView(adView, ad) {
                                    adViewDuration = it
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.wrapContentHeight(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LoadingBanner()
                                    ShimmerAdPlaceholderView()
                                }
                            }
                        }
                    }
                    if (state.tipImagesList[currentImageIndex] == AD) {
                        Row(
                            modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .height(44.dp)
                                .width(88.dp)
                                .clip(CircleShape)
                                .background(Color(0x66000000))
                                .clickable {
                                    if (state.tipImagesList[currentImageIndex] == AD && nativeAd != null) {
                                        progress = 0f
                                        currentImageIndex += 1
                                    } else
                                        onHide()
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(Modifier.weight(1f))
                            Icon(
                                painter = painterResource(R.drawable.ic_skip_ad),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )

                            Spacer(Modifier.width(4.dp))

                            Text(
                                text = stringResource(R.string.skip_ad),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(400),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(Modifier.weight(1f))
                        }
                    } else {
                        Box(
                            modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0x66000000))
                                .clickable {
                                    if (state.tipImagesList[currentImageIndex] == AD && nativeAd != null) {
                                        progress = 0f
                                        currentImageIndex += 1
                                    } else
                                        onHide()
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_cross),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier =
                                Modifier
                                    .size(44.dp)
                                    .padding(6.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(23.dp))
                // if (state.tipImagesList[currentImageIndex] != AD) {
                Row(
                    modifier =
                    Modifier
                        .padding(start = 21.dp, end = 39.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    AsyncImage(
                        model = currentTip?.mainImage,
                        modifier =
                        Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentDescription = null,
                        contentScale = ContentScale.FillHeight,
                    )
                    Spacer(modifier = Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.tip),
                            style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = FontFamily(Font(R.font.sf_pro)),
                                fontWeight = FontWeight(590),
                                color = Color(0x80FFFFFF),
                            ),
                        )
                        Text(
                            text = currentTip?.title ?: "",
                            style =
                            TextStyle(
                                fontSize = 20.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(600),
                                color = Color(0xFFFFFFFF),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(25.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_share),
                        contentDescription = null,
                        tint = Color.White,
                        modifier =
                        Modifier
                            .size(28.dp)
                            .padding(1.dp)
                            .clip(CircleShape)
                            .clickable {
                                shareImage(context, state.tipImagesList[currentImageIndex])
                                event(TipsContract.Event.LogShareAnalytics(SharePlace.TIPS))
                            },
                    )
                }
                // }
                Spacer(Modifier.height(bottomBarHeight + 30.dp))
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                isPaused =
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> true
                        Lifecycle.Event.ON_RESUME, Lifecycle.Event.ON_START -> false
                        else -> isPaused
                    }
            }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

@Composable
private fun BoxScope.NativeAdView(
    adView: NativeAdView,
    ad: NativeAd,
    onGetDuration: (duration: Float?) -> Unit = {},
) {
    var mediaView by remember { mutableStateOf<MediaView?>(null) }
    AndroidView(
        modifier =
        Modifier
            .padding(horizontal = 16.dp)
            .padding(top = 40.dp)
            .align(Alignment.Center)
            .clip(RoundedCornerShape(20.dp))
            .fillMaxWidth(),
        factory = { context ->
            adView.headlineView = adView.findViewById(R.id.ad_headline)
            (adView.headlineView as TextView).text = ad.headline
            adView.mediaView = adView.findViewById(R.id.ad_media)
            mediaView = adView.mediaView
            val shimmerCompose = adView.findViewById<ComposeView>(R.id.shimmer_compose)

            shimmerCompose.apply {
                isClickable = false
                isFocusable = false
                isFocusableInTouchMode = false
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }

            shimmerCompose.setContent {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .shimmerEffect()
                        .fillMaxSize()
                )
            }

            mediaView?.setOnHierarchyChangeListener(
                object : ViewGroup.OnHierarchyChangeListener {
                    override fun onChildViewAdded(
                        parent: View,
                        child: View,
                    ) {
                        if (child is ImageView) {
                            child.adjustViewBounds = true
                        }
                    }

                    override fun onChildViewRemoved(
                        parent: View,
                        child: View,
                    ) {
                    }
                },
            )

            mediaView?.mediaContent = ad.mediaContent
            mediaView?.clipToOutline = true
            mediaView?.outlineProvider =
                object : ViewOutlineProvider() {
                    override fun getOutline(
                        view: View,
                        outline: Outline,
                    ) {
                        outline.setRoundRect(0, 0, view.width, view.height, 20f)
                    }
                }
            mediaView?.let { mediaView ->
                mediaView.post {
                    val aspectRatio = ad.mediaContent?.aspectRatio ?: 1.777f
                    val width = mediaView.width
                    var height = (width / aspectRatio).toInt()

                    if (height > width * 0.8f) {
                        height = (width * 0.8f).toInt()
                    }

                    mediaView.layoutParams =
                        mediaView.layoutParams.apply {
                            this.height = height
                        }
                }
            }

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

            adView.priceView = adView.findViewById(R.id.tv_price)
            if (!ad.price.isNullOrEmpty()) {
                (adView.priceView as TextView).text = ad.price
                adView.priceView?.visibility = View.VISIBLE
            } else {
                adView.priceView?.visibility = View.GONE
            }


            adView.advertiserView = adView.findViewById(R.id.ad_advertiser)
            if (!ad.advertiser.isNullOrEmpty()) {
                (adView.advertiserView as TextView).text = ad.advertiser
            } else {
                (adView.advertiserView as TextView).visibility = View.GONE
            }

            adView.storeView = adView.findViewById(R.id.ad_store)
            if (!ad.store.isNullOrEmpty()) {
                (adView.storeView as TextView).text = ad.store
            } else {
                (adView.storeView as TextView).visibility = View.GONE
            }

            adView.findViewById<RatingBar>(R.id.ad_stars)?.let { ratingBar ->
                if (ad.starRating != null || ad.starRating == 0.0) {
                    ratingBar.rating = ad.starRating!!.toFloat()
                    ratingBar.progressDrawable.setColorFilter(
                        android.graphics.Color.parseColor("#00A95F"),
                        PorterDuff.Mode.SRC_ATOP,
                    )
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
            adView.adChoicesView = adChoicesView

            adView.setNativeAd(ad)
            adView
        },
    )
}


@Composable
fun ShimmerAdPlaceholderView() {
    val shimmer = rememberShimmer(
        shimmerBounds = ShimmerBounds.Window,
        theme = ShimmerTheme(
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            blendMode = BlendMode.SrcIn,
            rotation = 20f,
            shimmerWidth = 200.dp,
            shaderColors = listOf(
                Color.LightGray.copy(alpha = 0.6f),
                Color.LightGray.copy(alpha = 0.3f),
                Color.LightGray.copy(alpha = 0.6f)
            ),
            shaderColorStops = null
        )
    )


    Box(
        modifier = Modifier.wrapContentHeight(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .padding(16.dp)
        ) {
            // Media View
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .shimmer(shimmer)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorResource(R.color.ThemeRelatedGrayOnWhite).copy(alpha = 0.3f))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    // Icon
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .shimmer(shimmer)
                            .background(colorResource(R.color.ThemeRelatedGrayOnWhite).copy(alpha = 0.3f))
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Advertiser text
                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(16.dp)
                            .shimmer(shimmer)
                            .align(Alignment.CenterVertically)
                            .clip(RoundedCornerShape(4.dp))
                            .background(colorResource(R.color.ThemeRelatedGrayOnWhite).copy(alpha = 0.3f))
                    )
                }
            }


            Spacer(modifier = Modifier.height(16.dp))

            // Body
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(16.dp)
                    .shimmer(shimmer)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorResource(R.color.ThemeRelatedGrayOnWhite).copy(alpha = 0.3f))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Icon + Advertiser + CTA


            // CTA button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shimmer(shimmer)
                    .clip(RoundedCornerShape(50))
                    .background(colorResource(R.color.ThemeRelatedGrayOnWhite).copy(alpha = 0.3f))
            )
        }
    }
}


private fun shareImage(
    context: Context,
    imageUrl: String,
) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val bitmap =
                withContext(Dispatchers.IO) {
                    val url = URL(imageUrl)
                    BitmapFactory.decodeStream(url.openStream())
                }
            val imageFile = saveImageToCache(context, bitmap)
            val uri =
                FileProvider.getUriForFile(context, "${context.packageName}.provider", imageFile)

            val shareIntent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            context.startActivity(Intent.createChooser(shareIntent, "Share Image"))
        } catch (e: Exception) {
            Log.e("Share", "Error sharing image", e)
        }
    }
}

private fun saveImageToCache(
    context: Context,
    bitmap: Bitmap,
): File {
    val cachePath = File(context.cacheDir, "images")
    cachePath.mkdirs()

    val file = File(cachePath, "shared_image.png")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    return file
}

@Composable
fun CircularProgressBar(
    progress: Float, // Value between 0 and 100
    modifier: Modifier = Modifier,
    totalTicks: Int = 50,
    tickLength: Float = 10f,
    tickWidth: Float = 2f,
    circleRadius: Float = 80f,
    backgroundTickColor: Color = Color.LightGray,
    progressTickColor: Color = Color.Blue,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(circleRadius * 2.dp)) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val angleStep = 360f / totalTicks
            val filledTicks = (progress / 100f * totalTicks).toInt().coerceIn(0, totalTicks)

            repeat(totalTicks) { index ->
                val angle = index * angleStep - 90 // Start from top
                val isFilled = index < filledTicks
                val color = if (isFilled) progressTickColor else backgroundTickColor

                // Convert angle to radians
                val radians = Math.toRadians(angle.toDouble()).toFloat()
                val startX = centerX + (circleRadius - tickLength) * cos(radians)
                val startY = centerY + (circleRadius - tickLength) * sin(radians)
                val endX = centerX + circleRadius * cos(radians)
                val endY = centerY + circleRadius * sin(radians)

                drawLine(
                    color = color,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = tickWidth,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
fun LoadingBanner() {
    Row(
        modifier = Modifier
            .wrapContentSize()
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .gradientBackground(
                colors = listOf(Color(0xFFCF075A), Color(0xFF0DCDFD)),
                angle = 0f
            )
            .shimmerEffect()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ad_small),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = Color.White
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = stringResource(R.string.preparing_ads),
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(400),
                color = Color.White,
                textAlign = TextAlign.Center,
            )
        )
    }
}


@Preview
@Composable
fun PreviewProgressView() {
    CircularProgressBar(
        progress = 40f,
        modifier = Modifier.size(450.dp),
    )
}
