package com.hydroguru.app.presentation.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentWidth
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.hydroguru.app.R
import com.hydroguru.app.data.notification.NotificationType
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.mainActivity.MainActivity
import com.hydroguru.app.presentation.util.UnitConverter
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val OZ = "Oz"

private const val ML = "mL"

object VerticalWidget : GlanceAppWidget() {

    private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val allRecordsFlow = MutableStateFlow<List<Record>?>(emptyList())
    private val defaultVolumeFLow = MutableStateFlow<Int>(0)
    override suspend fun provideGlance(context: Context, id: GlanceId) {

        val filter = IntentFilter(UPDATE_ACTION)
        LocalBroadcastManager.getInstance(context).registerReceiver(updateReceiver, filter)
        provideContent {
            Content(context)
        }
    }

    const val UPDATE_ACTION = "com.hydroguru.app.WIDGET_UPDATE"

    val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            if (intent?.action == UPDATE_ACTION) {
                widgetScope.launch {
                    try {
                        val entryPoint = EntryPointAccessors.fromApplication(
                            context.applicationContext,
                            AppWidgetEntryPoint::class.java
                        )
                        val databaseRepository = entryPoint.databaseRepository()
                        val sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
                        allRecordsFlow.value = databaseRepository.getAllRecords() ?: emptyList()
                        defaultVolumeFLow.value = sharedPreferencesRepository.getWidgetVolume()
                        updateAll(context)
                    } catch (e: Exception) {
                        Log.e("WIDGET_ERROR", e.message.toString())
                    }
                }
            }
        }
    }

    @Composable
    private fun Content(context: Context) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppWidgetEntryPoint::class.java
        )

        var userInfo by remember { mutableStateOf<User?>(null) }
        val databaseRepository = entryPoint.databaseRepository()
        val sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        val firebaseDatabaseRepository = entryPoint.firebaseDatabaseRepository()
        val defaultVolume = defaultVolumeFLow.collectAsState()
        LaunchedEffect(Unit) {
            userInfo = databaseRepository.getUser()
            allRecordsFlow.value = databaseRepository.getAllRecords()
            defaultVolumeFLow.value = sharedPreferencesRepository.getWidgetVolume()
        }
        var waterAddedTrigger by remember { mutableIntStateOf(0) }
        LaunchedEffect(waterAddedTrigger) {
            if (waterAddedTrigger > 0) {
                val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val formattedDateTime = LocalDateTime.now().format(dateTimeFormatter)
                val record =  Record(
                    volume = defaultVolumeFLow.value,
                    dateTime = formattedDateTime
                )
                databaseRepository.addRecord(
                   record
                )
                if (firebaseDatabaseRepository.isUserLoggedIn()) {
                    firebaseDatabaseRepository.saveRecord(
                        databaseRepository.getLastRecord()
                    )
                }
                allRecordsFlow.value = databaseRepository.getAllRecords()
                updateAll(context)
                val horizontalWidgetIntent = Intent(HorizontalWidget.UPDATE_ACTION)
                LocalBroadcastManager
                    .getInstance(context)
                    .sendBroadcast(horizontalWidgetIntent)

            }
        }
        val allRecords = allRecordsFlow.collectAsState().value

        val today = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        var dailyGoal = userInfo?.dailyGoal
        LaunchedEffect(waterAddedTrigger) {
            withContext(Dispatchers.Default) {
                val todayRecords = allRecords?.filter {
                    try {
                        val recordDate = LocalDateTime.parse(it.dateTime, formatter)
                        recordDate.year == today.year &&
                                recordDate.month == today.month &&
                                recordDate.dayOfMonth == today.dayOfMonth
                    } catch (e: Exception) {
                        false
                    }
                }
                val fiftyPercentTexts = listOf(
                    context.getString(R.string.halfway_there_keep_the_momentum_going),
                    context.getString(R.string._50_complete_you_re_doing_amazing_let_s_finish_strong),
                    context.getString(R.string.you_re_right_on_track_just_a_few_more_sips_to_go),
                )
                val oneHundredPercentTexts = listOf(
                    context.getString(R.string.goal_reached_that_s_how_you_do_it_see_you_tomorrow),
                    context.getString(R.string.boom_you_nailed_your_hydration_goal_today_stay_proud),
                    context.getString(R.string.every_drop_counts_and_you_hit_them_all_well_done),
                )
                var todayRecordsSum = 0
                todayRecords?.forEach { todayRecordsSum += it.volume }
                dailyGoal?.let {
                    val dbContains50 = databaseRepository.getAllNotifications()
                        .filter { it.notificationTypeName == NotificationType.FiftyPercentGoal.name }
                        .any { it.dateTime.substring(0,10) == LocalDateTime.now().format(formatter).substring(0,10) }
                    val dbContains100 = databaseRepository.getAllNotifications()
                        .filter { it.notificationTypeName == NotificationType.OneHundredPercentGoal.name }
                        .any { it.dateTime.substring(0,10) == LocalDateTime.now().format(formatter).substring(0,10) }
                    if (todayRecordsSum >= it / 2 && todayRecordsSum < it && !dbContains50) {
                        databaseRepository.addNotification(
                            Notification(
                                0,
                                fiftyPercentTexts.random(),
                                NotificationType.FiftyPercentGoal.name,
                                dateTime = LocalDateTime.now().format(formatter),
                                false
                            )
                        )
                    } else if (todayRecordsSum >= it && !dbContains100) {
                        databaseRepository.addNotification(
                            Notification(
                                0,
                                oneHundredPercentTexts.random(),
                                NotificationType.OneHundredPercentGoal.name,
                                dateTime = LocalDateTime.now().format(formatter),
                                false
                            )
                        )
                    }
                }


            }
        }
        val waterMetricsName = userInfo?.waterMeasure
        val isProUser = userInfo?.subscriptionType == SubscriptionType.PAID

        val todayRecords = allRecords?.filter { record ->
            try {
                val recordDate = LocalDateTime.parse(record.dateTime, formatter)
                recordDate.year == today.year &&
                        recordDate.month == today.month &&
                        recordDate.dayOfMonth == today.dayOfMonth
            } catch (e: Exception) {
                false
            }
        }?.sortedByDescending { record ->
            LocalDateTime.parse(record.dateTime, formatter)
        }
        var currentIntake = todayRecords?.sumOf { it.volume } ?: 0
        if (waterMetricsName == WaterMeasure.OUNCES.name) {
            dailyGoal = dailyGoal?.let { UnitConverter.millilitersToOunces(it) }
            currentIntake = UnitConverter.millilitersToOunces(currentIntake)
        }
        val percentage = if (dailyGoal != null && dailyGoal > 0) {
            (currentIntake.toFloat() / dailyGoal.toFloat()) * 100
        } else {
            0f
        }
        val waterMeasureText = if (waterMetricsName == WaterMeasure.OUNCES.name) OZ else ML
        WidgetContent(percentage,
            currentIntake,
            dailyGoal ?: 0,
            waterMeasureText,
            defaultVolume.value,
            isProUser,
            onWaterAdded = { waterAddedTrigger++ })

    }

    @Composable
    private fun WidgetContent(
        percentage: Float,
        currentIntake: Int,
        dailyGoal: Int,
        waterMeasureText: String,
        defaultVolume: Int,
        isProUser: Boolean,
        onWaterAdded: () -> Unit,
    ) {
        val intakeTotalColor = ColorProvider(day = Color(0xCC000000), night = Color(0xCCFFFFFF))

        val mlLeft = if (dailyGoal > currentIntake) dailyGoal - currentIntake else 0
        Box(modifier = GlanceModifier.fillMaxSize()) {
            Column(
                GlanceModifier
                    .wrapContentWidth()
                    .background(ImageProvider(R.drawable.widget_vertical_bg))
                    .clickable(
                        onClick = actionStartActivity(MainActivity::class.java)
                    )
                    .padding(9.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressBar(
                    progress = percentage,
                    waterMeasureName = waterMeasureText,
                    currentIntake = currentIntake,
                    totalTicks = 40,
                    tickLength = 8f,
                    tickWidth = 1f,
                    circleRadius = 70f,
                    iconSize = 26.dp,
                    bodyTextSize = 10.sp,
                    currentIntakeFontSize = 32.sp
                )
                Spacer(GlanceModifier.defaultWeight())
                Row(
                    modifier = GlanceModifier.width(140.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Left for today",
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal,
                                color = ColorProvider(
                                    day = Color(0x80000000),
                                    night = Color(0x80FFFFFF)
                                ),
                            )
                        )
                        Text(
                            text = "$mlLeft $waterMeasureText",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = intakeTotalColor,
                            )
                        )
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    val defaultIntake =
                        if (waterMeasureText == ML) defaultVolume
                        else UnitConverter.millilitersToOunces(
                            defaultVolume
                        )
                    if (isProUser) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = GlanceModifier.background(ImageProvider(R.drawable.rounded_btn_blue_bg_12))
                                .clickable {
                                    onWaterAdded()
                                }
                                .padding(vertical = 7.dp, horizontal = 14.dp)
                        ) {
                            Image(
                                ImageProvider(R.drawable.ic_add_white),
                                contentDescription = null,
                                modifier = GlanceModifier.size(16.dp)
                            )
                            Spacer(GlanceModifier.height(4.dp))
                            Text(
                                text = "$defaultIntake $waterMeasureText",
                                style = TextStyle(
                                    textAlign = TextAlign.Center,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = androidx.glance.unit.ColorProvider(Color(0xFFFFFFFF)),
                                ),

                                )
                        }
                    } else {
                        Image(
                            ImageProvider(R.drawable.ic_widget_arrow_blue),
                            contentDescription = null,
                            modifier = GlanceModifier
                                .padding(end = 6.dp).size(20.dp)
                                .clickable(
                                    onClick = actionStartActivity(MainActivity::class.java)
                                )
                        )
                    }
                }
                Spacer(GlanceModifier.height(3.dp))


            }

        }
    }

}

class VerticalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget
        get() = VerticalWidget

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        LocalBroadcastManager.getInstance(context).unregisterReceiver(VerticalWidget.updateReceiver)
    }
}
