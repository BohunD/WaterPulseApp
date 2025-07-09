package com.hydroguru.app.presentation.historyReminders

import android.graphics.Outline
import android.graphics.PorterDuff
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.ads.nativead.AdChoicesView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.ConfirmDeleteModalBottomSheet
import com.hydroguru.app.presentation.historyReminders.viewmodel.HistoryRemindersContract
import com.hydroguru.app.presentation.historyReminders.viewmodel.HistoryRemindersViewModel
import com.hydroguru.app.presentation.homeScreen.views.DashedVerticalLine
import com.hydroguru.app.presentation.homeScreen.views.HistoryReminderRow
import com.hydroguru.app.presentation.homeScreen.views.TurnOnNotificationsMessage
import com.hydroguru.app.presentation.homeScreen.views.formatTo12HourTime
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.ui.mvi.use
import com.hydroguru.app.presentation.joinPro.shimmerEffect

@Composable
fun HistoryRemindersScreen(
    mainViewModel: MainActivityViewModel,
    date: String,
    onBackPressed: () -> Unit,
    onTurnOnNotificationsClicked: () -> Unit
) {
    val viewModel: HistoryRemindersViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    LaunchedEffect(Unit) {
        mainViewModel.loadNativeAd()
    }

    val nativeAd by mainViewModel.nativeAd.collectAsState()
    LaunchedEffect(Unit) {
        event(HistoryRemindersContract.Event.SetDate(date))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedMain))
            .padding(horizontal = 16.dp)
    ) {
        ButtonBack {
            onBackPressed()
            mainViewModel.loadNativeAd()
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.history_n_reminders),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(18.dp))

        HistoryReminderRow(
            modifier = Modifier,
            iconId = R.drawable.ic_next_reminder,
            text = stringResource(R.string.next_reminder),
            time = state.nextReminderTime,
        ) {
            event(HistoryRemindersContract.Event.ShowRemoveReminderBottomSheet(true))
        }
        if (!state.showNextReminder) {
            TurnOnNotificationsMessage(20.dp, onTurnOnNotificationsClicked)
        }
        state.todayIntakesList.forEachIndexed { index, record ->
            DashedVerticalLine(
                modifier = Modifier
                    .padding(start = 20.dp, top = if(state.showNextReminder) 4.dp else 0.dp, bottom = 4.dp)
                    .height(14.dp)
            )
            val historyText = if (state.waterMeasureName == WaterMeasure.LITERS.name)
                "+" + record.volume.toString() + " " + stringResource(R.string.ml)
            else "+" + UnitConverter.millilitersToOunces(record.volume).toString() + " " + stringResource(R.string.oz)

            HistoryReminderRow(
                modifier = Modifier,
                iconId = R.drawable.ic_drop,
                text = formatTo12HourTime(state.timeFormatName, record.dateTime),
                time =  historyText
            ) {
                event(HistoryRemindersContract.Event.ShowRecordOptions(record))
            }
            Log.d("HISTORY_REMINDERS", "index == 3 && nativeAd != null && state.showAd: ${index == 3 }, ${ nativeAd != null }, ${state.showAd}")
            if (index == 3 && nativeAd != null && state.showAd) {
                DashedVerticalLine(
                    modifier = Modifier
                        .padding(start = 20.dp, top = 4.dp, bottom = 4.dp)
                        .height(14.dp)
                )
                Box(Modifier.fillMaxWidth()) {
                    val context = LocalContext.current
                    val inflater = LayoutInflater.from(context)
                    val adView = inflater.inflate(R.layout.native_ad_layout_small, null) as NativeAdView
                        SmallNativeAd(adView, nativeAd!!)

                }
            }

        }
        Spacer(Modifier.height(32.dp))
    }
    if (state.showRemoveRecordBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.record_options),
            buttonText = stringResource(R.string.remove),
            onRemove = { event(HistoryRemindersContract.Event.DeleteRecord) },
            onDismiss = { event(HistoryRemindersContract.Event.HideRecordOptions) })
    }
    if (state.showRemoveReminderBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.reminder_options),
            buttonText = stringResource(R.string.remove),
            onRemove = { event(HistoryRemindersContract.Event.CancelNextReminder) },
            onDismiss = { event(HistoryRemindersContract.Event.ShowRemoveReminderBottomSheet(false)) })
    }
}


@Composable
fun BoxScope.SmallNativeAd(
    adView: NativeAdView,
    ad: NativeAd,
) {
    AndroidView(
        modifier =
            Modifier
                .padding(bottom = 8.dp)
                .align(Alignment.BottomEnd)
                .clip(RoundedCornerShape(20.dp))
                .fillMaxWidth(),
        factory = { context ->
            adView
            adView.headlineView = adView.findViewById(R.id.ad_headline)
            (adView.headlineView as TextView).text = ad.headline

            adView.mediaView = adView.findViewById(R.id.ad_media)
            val mediaView = adView.mediaView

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

            mediaView?.setMediaContent(ad.mediaContent)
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
            mediaView?.post {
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
            } else {
                (adView.priceView as TextView).text = context.getString(R.string.free_upper)
            }

            adView.advertiserView = adView.findViewById(R.id.ad_advertiser)
            if (!ad.advertiser.isNullOrEmpty()) {
                (adView.advertiserView as TextView).text = ad.advertiser
            } else {
                (adView.advertiserView as TextView).visibility = View.GONE
            }

            adView.findViewById<RatingBar>(R.id.ad_stars)?.let { ratingBar ->
                if (ad.starRating != null) {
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
            adView.setAdChoicesView(adChoicesView)

            adView.setNativeAd(ad)
            adView
        },
    )
    Row(modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 12.dp)
        .fillMaxWidth()){
        Column(Modifier.width(30.dp)) {
            Text(
                text = " ",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                )
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = " ",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                )
            )
        }

        Spacer(Modifier.weight(1f))
        Column(modifier = Modifier
            .align(Alignment.CenterVertically)) {
            Text(
                modifier = Modifier
                    .width(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
                    .padding(vertical = 6.dp),
                text = ad.callToAction.toString(),
                style = TextStyle(
                    fontSize = 20.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.Transparent,
                )
            )
            if(!ad.advertiser.isNullOrEmpty()){
                Text(
                    text = "",
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.8.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                    )
                )
            }
        }
    }

}