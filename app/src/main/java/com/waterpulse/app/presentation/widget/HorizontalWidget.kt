package com.waterpulse.app.presentation.widget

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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.util.UnitConverter
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object HorizontalWidget : GlanceAppWidget() {

    private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val allRecordsFlow =  MutableStateFlow<List<Record>?> (emptyList())
    override suspend fun provideGlance(context: Context, id: GlanceId) {

        val filter = IntentFilter(UPDATE_ACTION)
        LocalBroadcastManager.getInstance(context).registerReceiver(updateReceiver, filter)
        provideContent {
            Content(context)
        }


    }

    const val UPDATE_ACTION = "com.waterpulse.app.WIDGET_UPDATE"

    val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            if (intent?.action == UPDATE_ACTION) {
                widgetScope.launch {
                    try{
                        val entryPoint = EntryPointAccessors.fromApplication(
                            context.applicationContext,
                            AppWidgetEntryPoint::class.java
                        )
                        val databaseRepository = entryPoint.databaseRepository()
                        allRecordsFlow.value = databaseRepository.getAllRecords()?: emptyList()
                        updateAll(context)
                    }catch (e:Exception){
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
        LaunchedEffect(Unit) {
            userInfo = databaseRepository.getUser()
            allRecordsFlow.value = databaseRepository.getAllRecords()
        }
        var waterAddedTrigger by remember { mutableIntStateOf(0) }

        LaunchedEffect(waterAddedTrigger) {
            if (waterAddedTrigger > 0) {
                val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val formattedDateTime = LocalDateTime.now().format(dateTimeFormatter)
                databaseRepository.addRecord(
                    Record(
                        volume = 150,
                        dateTime = formattedDateTime
                    )
                )
                allRecordsFlow.value = databaseRepository.getAllRecords()
                Log.d(
                    "WIDGET_LAUNCHED2",
                    "Water added, trigger: $waterAddedTrigger,\nallRecords size: ${allRecordsFlow.value?.size} "
                )
            }
        }
        val waterMetricsName = userInfo?.waterMeasure
        val allRecords = allRecordsFlow.collectAsState().value

        val today = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        var dailyGoal = userInfo?.dailyGoal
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
        val waterMeasureText = if (waterMetricsName == WaterMeasure.OUNCES.name) "Oz" else "mL"
        val defaultVolume = sharedPreferencesRepository.getDefaultWaterVolume()
        WidgetContent(percentage, currentIntake, dailyGoal ?: 0, waterMeasureText, defaultVolume,
            onWaterAdded = { waterAddedTrigger++ })

    }

    @Composable
     fun WidgetContent(
        percentage: Float,
        currentIntake: Int,
        dailyGoal: Int,
        waterMeasureText: String,
        defaultVolume: Int,
        onWaterAdded: () -> Unit,
    ) {
        val backgroundColor = ColorProvider(day = Color(0xFFE9E9E9), night = Color(0xFF282828))
        val textColor = ColorProvider(day = Color(0xFF141A1E), night = Color(0xFFFFFFFF))
        val dividerColor = ColorProvider(day = Color(0x1A000000), night = Color(0x1AFFFFFF))
        val mlLeft = if (dailyGoal > currentIntake) dailyGoal - currentIntake else 0
        val glassesLeft =
            if (mlLeft > 0) (mlLeft / defaultVolume).toString() else "0"
        Row(modifier = GlanceModifier.fillMaxWidth().background(ImageProvider( R.drawable.widget_horizontal_bg))) {
            Column(modifier = GlanceModifier.padding(start = 12.dp, top = 11.dp)) {
                for(i in 0..<3){
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(provider = ImageProvider(R.drawable.ic_drop_widget), contentDescription = null,
                            modifier = GlanceModifier.size(24.dp))
                        Spacer(GlanceModifier.width(4.dp))
                        Column {
                            Text(
                                text = "15:30",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = androidx.glance.unit.ColorProvider(colorResource(R.color.ThemeRelatedSecondary)),
                                )
                            )
                            Text(
                                text = "+200 mL",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = androidx.glance.unit.ColorProvider(colorResource(R.color.ThemeRelatedContent)),
                                )
                            )
                        }
                    }
                    Spacer(GlanceModifier.height(10.dp))
                }
            }
        }
        /*Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(onClick = actionStartActivity(MainActivity::class.java))
                .background(backgroundColor)
                .padding(top = 20.dp, bottom = 20.dp, end = 30.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier.padding(start = 20.dp)
                ) {
                    Image(
                        provider = ImageProvider(getProgressImage(percentage)),
                        contentDescription = null,
                        modifier = GlanceModifier.height(90.dp)
                    )

                    Text(
                        text = "${percentage.toInt()}%",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = androidx.glance.unit.ColorProvider(Color.White),

                            )
                    )
                }
                Spacer(GlanceModifier.width(18.dp))
                Column(modifier = GlanceModifier) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your today’s water\nintake progress:",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = textColor,
                            )
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        Column(modifier = GlanceModifier, horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$currentIntake $waterMeasureText",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textColor,
                                )
                            )
                            Text(
                                text = "/$dailyGoal $waterMeasureText",
                                style = TextStyle(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = androidx.glance.unit.ColorProvider(Color(0xFF808080)),
                                )
                            )
                        }
                    }
                    Spacer(GlanceModifier.height(8.dp))
                    Box(GlanceModifier.fillMaxWidth().height(1.dp).background(dividerColor)) {}
                    Spacer(GlanceModifier.height(8.dp))
                    Row(
                        GlanceModifier.background(ImageProvider(R.drawable.widget_blue_bg))
                            .padding(6.dp), verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$mlLeft $waterMeasureText left",
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = textColor,
                            )
                        )
                        Spacer(GlanceModifier.width(12.dp))
                        Image(
                            provider = ImageProvider(R.drawable.ic_water_glass),
                            contentDescription = null,
                            modifier = GlanceModifier.height(14.dp)
                        )
                        Spacer(GlanceModifier.width(6.dp))

                        Text(
                            text = "~ $glassesLeft ",
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = textColor,
                            )
                        )

                        Text(
                            text = "glass of water",
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal,
                                color = androidx.glance.unit.ColorProvider(Color(0xFF808080)),
                            )
                        )
                    }
                }


            }
            Spacer(GlanceModifier.height(16.dp))
            Row(
                GlanceModifier.fillMaxWidth().padding(start = 28.dp)
            ) {
                Box(
                    GlanceModifier.fillMaxWidth()
                        .background(ImageProvider(R.drawable.rounded_btn_blue_bg_8))
                        .clickable {
                            onWaterAdded()
                            Log.d("WIDGET_CLICKABLE", "")
                        }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+ Add water intake",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = androidx.glance.unit.ColorProvider(Color.White),
                            textAlign = TextAlign.Center
                        ),
                        modifier = GlanceModifier.fillMaxWidth()
                    )
                }
            }
        }*/
    }

    private fun getProgressImage(progress: Float): Int {
        return when {
            progress == 0f -> R.drawable.notification_progress_0
            progress > 0f && progress <= 10f -> R.drawable.notification_progress_10
            progress > 10f && progress <= 20f -> R.drawable.notification_progress_20
            progress > 20f && progress <= 30f -> R.drawable.notification_progress_30
            progress > 30f && progress <= 40f -> R.drawable.notification_progress_40
            progress > 40f && progress <= 50f -> R.drawable.notification_progress_50
            progress > 50f && progress <= 60f -> R.drawable.notification_progress_60
            progress > 60f && progress <= 70f -> R.drawable.notification_progress_70
            progress > 70f && progress <= 80f -> R.drawable.notification_progress_80
            progress > 80f && progress <= 90f -> R.drawable.notification_progress_90
            progress > 90f && progress <= 100f -> R.drawable.notification_progress_100
            else -> R.drawable.notification_progress_100
        }
    }
}

class ContentHorizontalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget
        get() = HorizontalWidget

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        LocalBroadcastManager.getInstance(context).unregisterReceiver(HorizontalWidget.updateReceiver)
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 200, heightDp = 150)
@Composable
fun ContentPreview(){
    HorizontalWidget.WidgetContent(
        45f, 1000, 2500, "ml", 2500, {}
    )
}/*
@Composable
fun CircularProgressBar(
    progress: Float, // Value between 0 and 100
    modifier: GlanceModifier = GlanceModifier,
    totalTicks: Int = 50,
    tickLength: Float = 10f,
    tickWidth: Float = 2f,
    circleRadius: Float = 120f,
    backgroundTickColor: Int = R.color.ThemeRelatedSecondary,
    progressTickColor: Int = R.color.PrimaryColorPrimary
) {
    val bitmap = createProgressBitmap(
        progress = progress,
        totalTicks = totalTicks,
        tickLength = tickLength,
        tickWidth = tickWidth,
        circleRadius = circleRadius,
        backgroundTickColor = backgroundTickColor,
        progressTickColor = progressTickColor
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = null,
            modifier = GlanceModifier.size((circleRadius * 2).dp)
        )
    }
}

private fun createProgressBitmap(
    progress: Float,
    totalTicks: Int,
    tickLength: Float,
    tickWidth: Float,
    circleRadius: Float,
    backgroundTickColor: Int,
    progressTickColor: Int
): Bitmap {
    val bitmap = Bitmap.createBitmap(
        (circleRadius * 2).toInt(),
        (circleRadius * 2).toInt(),
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        isAntiAlias = true
        strokeWidth = tickWidth
        strokeCap = Paint.Cap.ROUND
    }

    val centerX = circleRadius
    val centerY = circleRadius
    val angleStep = 360f / totalTicks
    val filledTicks = (progress / 100f * totalTicks).toInt().coerceIn(0, totalTicks)

    repeat(totalTicks) { index ->
        val angle = index * angleStep - 90 // Start from top
        val isFilled = index < filledTicks
        paint.color = if (isFilled) progressTickColor else backgroundTickColor

        val radians = Math.toRadians(angle.toDouble()).toFloat()
        val startX = centerX + (circleRadius - tickLength) * cos(radians)
        val startY = centerY + (circleRadius - tickLength) * sin(radians)
        val endX = centerX + circleRadius * cos(radians)
        val endY = centerY + circleRadius * sin(radians)

        canvas.drawLine(startX, startY, endX, endY, paint)
    }

    return bitmap
}*/